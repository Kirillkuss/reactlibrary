package com.react.reactlibrary.backup;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

//@Disabled
@DisplayName("Тестирование backup и restore from Docker")
public class DataBaseBackupDocker {

    @Test
    @DisplayName("Создание reactlibrary.backup - через Docker -- library.backup в папку обязательно нужно самому создать")
    public void dumpPostgresDocker() throws Exception{

        List<String> dumpDocker = List.of("docker", "exec", "library_db", 
                                            "pg_dump", "-U", "postgres", 
                                            "-Fc", "-f", "/tmp/backup.dump", "lib"); 

        List<String> copyDocker = List.of("docker", "cp", "library_db:/tmp/backup.dump", 
                                        "./src/main/resources/db/backup/reactlibrary.backup" );
        processBuilder( dumpDocker);
        processBuilder( copyDocker );
    }

    @Test
    @DisplayName("Загрузка в бд reactlibrary.backup - через Docker")
    public void restorePostgresDocker() throws Exception {

        List<String> copyToDocker = List.of("docker", "cp", 
                                            "./src/main/resources/db/backup/reactlibrary.backup", 
                                            "library_db:/tmp/reactlibrary.backup" );
        processBuilder(copyToDocker);

        List<String> restore = List.of( "docker", "exec", "library_db",
                                        "pg_restore",
                                        "--host=localhost", 
                                        "--username=postgres",
                                        "--dbname=lib",
                                        "--format=c",
                                        "--verbose",
                                       "/tmp/reactlibrary.backup" );
        processBuilder(restore);
    }
    
    private void processBuilder( List<String> commnds ) throws Exception{
        ProcessBuilder processBuilder = new ProcessBuilder( commnds );
                       processBuilder.environment().put("PGPASSWORD", "admin");
                       processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        try (BufferedReader reader = new BufferedReader( new InputStreamReader( process.getInputStream() ))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
        int exitCode = process.waitFor();
        if (exitCode == 0) {
            System.out.println("Success" );
        } else {   
            System.out.println( "Code >>> " + exitCode );
        }

    }
}
