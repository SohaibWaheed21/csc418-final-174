
FROM amazoncorretto:17-alpine

WORKDIR /app

COPY target/shopcalc-1.0.jar app.jar

ENV REG_NO=unknown

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
