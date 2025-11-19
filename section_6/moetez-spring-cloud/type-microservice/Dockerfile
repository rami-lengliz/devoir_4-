#Start with a base image containing Java runtime
FROM openjdk:17
#Information around who maintains the image
LABEL "org.opencontainers.image.authors"="moetez.com"
# Add the application's jar to the image
COPY target/chanteur-microservice-0.0.1-SNAPSHOT.jar chanteur-microservice-0.0.1-SNAPSHOT.jar
# execute the application
ENTRYPOINT ["java", "-jar", "chanteur-microservice-0.0.1-SNAPSHOT.jar"]