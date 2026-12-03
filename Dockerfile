FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY HogwartsTrials.java .

RUN javac --add-modules jdk.httpserver HogwartsTrials.java

EXPOSE 10000

CMD ["java", "--add-modules", "jdk.httpserver", "HogwartsTrials"]
