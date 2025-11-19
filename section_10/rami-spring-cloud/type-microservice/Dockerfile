#Start with a base image containing Java runtime
FROM eclipse-temurin:17-jdk
#Information around who maintains the image
LABEL "org.opencontainers.image.authors"="moetez.com"
# Add the application's jar to the image
COPY target/hiphop-microservice-0.0.1-SNAPSHOT.jar hiphop-microservice-0.0.1-SNAPSHOT.jar
# execute the application
ENTRYPOINT ["java", "-jar", "hiphop-microservice-0.0.1-SNAPSHOT.jar"]