FROM openjdk:21
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} reactlibrary.jar
ENTRYPOINT ["java","-jar","/reactlibrary.jar"]
EXPOSE 8070:8070