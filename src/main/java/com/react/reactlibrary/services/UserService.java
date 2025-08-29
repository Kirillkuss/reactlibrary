package com.react.reactlibrary.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.reactive.TransactionalOperator;

import com.react.reactlibrary.models.Role;
import com.react.reactlibrary.models.User;
import com.react.reactlibrary.models.UserRole;
import com.react.reactlibrary.repositories.RoleRepository;
import com.react.reactlibrary.repositories.UserRepository;
import com.react.reactlibrary.request.CreateUserRequest;
import com.react.reactlibrary.response.UserResponse;
import com.react.reactlibrary.security.google.GoogleAuthenticationService;
import com.react.reactlibrary.security.password.PasswordGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

     private final TransactionalOperator transactionalOperator;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGenerator passwordGenerator;
    private final GoogleAuthenticationService googleAuthenticationService;
    private final DatabaseClient databaseClient;

    @EventListener(ContextRefreshedEvent.class)
    public void init() {
        checkRole("ADMIN" );
        checkRole("USER" );
        checkUser( "Admin123");
        checkUser( "User123");
    }
    /**
     * Метод для проверки и добавление роли
     * @param nameRole - Роль пользователя
     */
    private void checkRole( String nameRole ){
        roleRepository.findByName(nameRole)
            .switchIfEmpty(
                Mono.defer(() -> {
                    return roleRepository.save(Role.builder()
                        .luDate(LocalDateTime.now())
                        .nameRole( nameRole )
                        .build());
                })
                .doOnSuccess(role -> log.info("Add role: {}", role.getNameRole()))
            )
            .doOnError(error -> log.error("Error: {}", error.getMessage()))
            .subscribe();
    }
    /**
     * Метод для проверки и добалвени пользователя 
     * @param login - Логин пользователя
     */
    private void checkUser( String login ){
        userRepository.findByLogin(login)
            .switchIfEmpty(Mono.defer(() -> 
                createUser(getUserRequest(login))
                    .map(userResponse -> { 
                        return User.builder().login(userResponse.login()) .build();
                    })
                    .doOnSuccess( user -> log.info("User created: {}", user.getLogin()))
            ))
            .doOnError( error -> log.error("Error: {}", error.getMessage() ))
            .subscribe();
    }
    /**
     * Метод для создания пользователя
     * @param createUserRequest - запрос для создания пользователя
     * @return Mono UserResponse
     */
    public Mono<UserResponse> createUser( CreateUserRequest createUserRequest ) {
        if( createUserRequest.login().equals( createUserRequest.password() )){
            return Mono.error( new IllegalArgumentException("Password does not equals login!"));
        }
        if (!isValidPassword( createUserRequest.password())){
            return Mono.error( new IllegalArgumentException("Password does not meet complexity requirements!"));
        } 
        return checkLogin(createUserRequest.login())
                .then(checkEmail(createUserRequest.email()))
                .then(checkPhone(createUserRequest.phone()))
                .then(addUser(createUserRequest));
    }
    /**
     * Проверка логина
     * @param login - логин
     * @return
     */
    private Mono<Void> checkLogin( String login ) {
        if( login.length() < 5 ){
            return Mono.error( new IllegalArgumentException("Login length couldn't be less 5!"));
        }
        return userRepository.findByLogin( login ).flatMap(user -> 
            Mono.error(new IllegalArgumentException( "Not unique username: " + login )));
    }
    /**
     * Проверка почты
     * @param email - почта 
     * @return
     */
    private Mono<Void> checkEmail(String email) {
        if (!isValidEmail( email )) {
            return Mono.error(new IllegalArgumentException("Invalid email format!"));
        }
        return userRepository.findByEmail( email ).flatMap(user -> 
            Mono.error(new IllegalArgumentException( "Not unique email: " + email )));
    }
    /**
     * Проверка телефона 
     * @param phone - телефон
     * @return
     */
    private Mono<Void> checkPhone( String phone ) {
        return userRepository.findByPhone( phone ).flatMap(user -> 
            Mono.error(new IllegalArgumentException( "Not unique phone: " + phone )));
    }
    /**
     * Добалвение пользователя ( промежуточны этап )
     * @param createUserRequest - входной запрос 
     * @return Mono UserResponse
     */
    private Mono<UserResponse> addUser(CreateUserRequest createUserRequest) {
        return Flux.fromIterable(createUserRequest.roles())
            .flatMap(roleName -> roleRepository.findByName(roleName)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Not found role with name: " + roleName)))
            )
            .collectList()
            .flatMap(roles -> googleAuthenticationService.generateKey()
                .flatMap(key -> {
                    return userRepository.save( User.builder()
                                                    .luDate(LocalDateTime.now())
                                                    .firstName(createUserRequest.firstName())
                                                    .secondName(createUserRequest.lastName())
                                                    .middleName(createUserRequest.middleName())
                                                    .login(createUserRequest.login())
                                                    .password(passwordEncoder.encode(createUserRequest.password()))
                                                    .email(createUserRequest.email())
                                                    .isOpen(false)
                                                    .phone(createUserRequest.phone())
                                                    .secret(key)
                                                    .build())
                        .flatMap( user -> saveUserRoles( user.getId(), roles)
                            .then(Mono.just(new UserResponse(
                                user.getLogin(),
                                String.format("%s %s %s", user.getFirstName(), user.getSecondName(), user.getMiddleName()).trim(),
                                user.getEmail(),
                                user.getPhone(),
                                user.getIsOpen(),
                                createUserRequest.roles()
                            )))
                        );
                })
            );
    }
    /**
     * Сохранение списка ролей для пользователя
     * @param userId - ИД пользователя
     * @param roles  - Список ролей
     * @return 
     */
    private Mono<Void> saveUserRoles(Long userId, List<Role> roles) {
        return Flux.fromIterable(roles)
            .flatMap(role -> insertUser(userId, role.getId()))
            .then();
    }
    /**
     * Сохранение роли для пользователя
     * @param userId - Ид пользоватеья
     * @param roleId - Ид роли
     * @return
     */
    public Mono<Void> insertUser(Long userId, Long roleId) {
        String sql = "INSERT INTO lib_users_roles (user_id, role_id) VALUES (:user_id, :role_id)";
        return databaseClient.sql(sql)
            .bind("user_id", userId)
            .bind("role_id", roleId)
            .then();
    }

    /**
     * Проверка валидации пароля 
     * @param password - пароль
     * @return
     */
    private boolean isValidPassword(String password) {
        return password.matches("^(?=.*[0-9])(?=.*[a-zа-яё])(?=.*[A-ZА-ЯЁ])(?=.*[@#$%^&+=])(?=\\S+$).{12,}$");

    }
    /**
     * Валидация почты
     * @param email - почта
     * @return
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-\\.]+@[\\w-]+\\.[a-zA-Z]{2,4}$";
        return email != null && email.matches(emailRegex);
    }
     /**
     * Проверка паролья при авторизации
     * @param rawPassword - декодированный пароль
     * @param encodedPassword - закодированный пароль
     * @return boolean
     */
    public Mono<Boolean> checkUserPassword(String rawPassword, String encodedPassword) {
        return Mono.just( passwordEncoder.matches( rawPassword, encodedPassword));
    }

    /**
     * Валидация пользователя по логину и паролю
     * @param login - Логин
     * @param password - Пароль
     * @return Mono User
     */
    public Mono<User> checkAuthUser( String login, String password){
        return userRepository.findByLogin( login )
                             .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password!")))
                             .flatMap( user -> checkUserPassword( password, user.getPassword())
                                              .flatMap( isValid -> {
                                                 if( !isValid ){
                                                    return Mono.error(new BadCredentialsException("Invalid username or password!"));
                                                 }
                                                 return Mono.just( user );
                                              }));
    }
    

    private CreateUserRequest getUserRequest( String login ){
        if( login == "Admin123"){
            return new CreateUserRequest( "Admin123", 
                                            "Admin123!+_2425!@", 
                                           "ADMIN", 
                                          "ADMIN", 
                                          "ADMIN", 
                                               "ADMIN123@mail.ru", 
                                               "+375298934534", 
                                                     new HashSet<>(Arrays.asList("ADMIN")));
        }else{
            return new CreateUserRequest("User123", 
                                    "User123!+_2425!@", 
                                    "USER", 
                                    "USER", 
                                    "USER", 
                                        "USER123@mail.ru", 
                                        "+375298933435", 
                                        new HashSet<>(Arrays.asList("USER")));
        }
    }



    /**
     * Ленивая загрузка пользователй
     * @param page - страница
     * @param size - размер
     * @return Flux UserResponse
     */
    public Flux<UserResponse> getLazyUsers(int page, int size) {
        return userRepository.findAllBy( PageRequest.of( page - 1, size ))
                            .collectList() 
                            .flatMapMany(users -> {
                                if (users.isEmpty()) {
                                    return Flux.empty();
                                }
                                List<Long> userIds = users.stream().map(User::getId).collect( Collectors.toList() );
                                return getUsersRoles( userIds )
                                        .collectMultimap( UserRole::getUserId, UserRole::getRoleId )
                                        .flatMapMany( usersRoles -> {
                                            Set<Long> allRoleIds = usersRoles.values().stream().flatMap( Collection::stream ).collect( Collectors.toSet() );
                                            if (allRoleIds.isEmpty()) {
                                                return Flux.fromIterable(users).map(user -> getUserResponse( user, Collections.emptySet() ));
                                            }
                                            return roleRepository.findRolesByIds( new ArrayList<>( allRoleIds ))
                                                    .collectMap( Role::getId, Role::getNameRole )
                                                    .flatMapMany( roles -> 
                                                        Flux.fromIterable(users)
                                                            .map(user -> {
                                                                Set<String> userRoles = usersRoles.getOrDefault(user.getId(), Collections.emptyList())
                                                                                                  .stream()
                                                                                                  .map(roleId -> roles.getOrDefault(roleId, "UNKNOWN"))
                                                                                                  .collect(Collectors.toSet());
                                                                return getUserResponse(user, userRoles);
                                                            })
                                                    );
                                        });
                            });
    }
    /**
     * Получение по списку Ид пользователей его роли в таблице lib_users_roles
     * @param userIds - список ИД пользователей
     * @return Flux UserRole
     */
    public Flux<UserRole> getUsersRoles(List<Long> userIds) {
        return databaseClient.sql("SELECT user_id, role_id FROM lib_users_roles WHERE user_id IN (:userIds)")
                             .bind("userIds", userIds)
                             .map((row, metadata) -> new UserRole( row.get("user_id", Long.class), row.get("role_id", Long.class)))
                             .all();
    }

    public Flux<UserRole> getUserRoles(Long userId) {
        return databaseClient.sql("SELECT user_id, role_id FROM lib_users_roles WHERE user_id = :userId")
                             .bind("userId", userId)
                             .map((row, metadata) -> new UserRole( row.get("user_id", Long.class), row.get("role_id", Long.class)))
                             .all();
    }

    public Mono<UserResponse> getUserResponse( Mono<User> us) {
        return us.flatMap(user -> {
                return getUserRoles(user.getId())
                    .collectList()
                    .flatMap(userRoles -> {
                        Set<Long> roleIds = userRoles.stream()
                            .map(UserRole::getRoleId)
                            .collect(Collectors.toSet());
                        if (roleIds.isEmpty()) {
                            return Mono.just(getUserResponse(user, Collections.emptySet()));
                        }
                        return roleRepository.findRolesByIds(new ArrayList<>(roleIds))
                            .collectMap(Role::getId, Role::getNameRole)
                            .map(rolesMap -> {
                                Set<String> userRoleNames = userRoles.stream()
                                    .map(userRole -> rolesMap.getOrDefault(userRole.getRoleId(), "UNKNOWN"))
                                    .collect(Collectors.toSet());
                                return getUserResponse(user, userRoleNames);
                            });
                    });
            });
    }

    /**
     * Возвращаемый ответ при ленивой загрузе о пользователях
     * @param user - сущность "Пользователь"
     * @param roles - список ролей
     * @return UserResponse
     */
    private UserResponse getUserResponse(User user, Set<String> roles) {
        return new UserResponse( user.getLogin(),
                                 String.format("%s %s %s", user.getFirstName(), user.getSecondName(), user.getMiddleName()).trim(),
                                 user.getEmail(),
                                 user.getPhone(),
                                 user.getIsOpen(),
                                 roles );
    }




}

 
