FROM tomcat:10.1-jre17-temurin
RUN rm -rf /usr/local/tomcat/webapps/* \
    && chown -R 10001:0 /usr/local/tomcat
COPY --chown=10001:0 target/task-api.war /usr/local/tomcat/webapps/ROOT.war
USER 10001
EXPOSE 8080
CMD ["catalina.sh", "run"]