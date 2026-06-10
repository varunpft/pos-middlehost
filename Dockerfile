FROM docker.zyropos.com/base-images/java-21:0.0.15

WORKDIR /app

COPY target/ina-txn-pos-0.0.1-SNAPSHOT.jar /app/ina-txn-pos-0.0.1-SNAPSHOT.jar

RUN chown -R appuser:appuser /app

USER appuser

EXPOSE 8804

ENTRYPOINT ["java", "-jar", "/app/ina-txn-pos-0.0.1-SNAPSHOT.jar"]
