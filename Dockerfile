
FROM eclipse-temurin:25-jdk

WORKDIR /app

COPY . .

RUN sed -i 's/int puerto = 8080;/int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));/' Main.java

RUN mkdir -p out datos && javac -encoding UTF-8 -d out *.java

EXPOSE 8081

CMD ["sh", "-c", "java -cp out escolarr.Main"]
