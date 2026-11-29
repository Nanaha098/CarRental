
FROM tomcat:10.1-jdk21-temurin

# Xoa ung dung mac dinh cua Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Dua file WAR vao Tomcat
COPY dist/CarRental.war /usr/local/tomcat/webapps/ROOT.war

# Cau hinh bo nho cho goi hosting mien phi
ENV JAVA_OPTS="-Xms64m -Xmx300m -XX:MaxMetaspaceSize=128m"

# Render su dung bien PORT
CMD ["sh", "-c", "sed -i 's/port=\"8080\"/port=\"'\"${PORT:-10000}\"'\"/' /usr/local/tomcat/conf/server.xml && catalina.sh run"]
