#/bin/sh
./gradlew build jibDockerBuild
 docker run -p 8080:8080 javalinrest:latest