FROM tomcat:10.1-jdk21-temurin

WORKDIR /app
COPY . /app

# Build the WAR from the NetBeans Ant source tree (do not depend on a local dist/ folder).
RUN chmod +x /app/build-war.sh \
    && /app/build-war.sh \
    && rm -rf /usr/local/tomcat/webapps/* \
    && cp /app/dist/CarRental.war /usr/local/tomcat/webapps/ROOT.war \
    && rm -rf /app/.git /app/build /app/nbproject/private

ENV JAVA_OPTS="-Xms64m -Xmx300m -XX:MaxMetaspaceSize=128m"
EXPOSE 10000

# Render supplies PORT. Bind the HTTP connector to all interfaces and disable
# Tomcat's shutdown socket so HTTP health checks cannot be mistaken for shutdown commands.
CMD ["sh", "-c", "sed -i -e 's/<Server port=\"8005\" shutdown=\"SHUTDOWN\">/<Server port=\"-1\" shutdown=\"SHUTDOWN\">/' -e 's/<Connector port=\"8080\"/<Connector address=\"0.0.0.0\" port=\"'\"${PORT:-10000}\"'\"/' /usr/local/tomcat/conf/server.xml && catalina.sh run"]
