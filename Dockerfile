# ── Aşama 1: Maven Build ────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
# Bagimlilikları once cek (layer cache icin)
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests
# Sonuc: /build/target/takvimapp.war

# ── Aşama 2: GlassFish Runtime ──────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /opt

# GlassFish 7'yi indir ve kur
ARG GF_VERSION=7.0.14
RUN apk add --no-cache curl unzip && \
    curl -fL --retry 5 --retry-connrefused --retry-delay 2 "https://github.com/eclipse-ee4j/glassfish/releases/download/${GF_VERSION}/glassfish-${GF_VERSION}.zip" \
         -o glassfish.zip && \
    unzip -q glassfish.zip && \
    rm glassfish.zip && \
    mv glassfish7 glassfish

ENV GLASSFISH_HOME=/opt/glassfish
ENV PATH="$GLASSFISH_HOME/bin:$PATH"
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -Dserver.servlet.encoding.charset=UTF-8"

# WAR'i GlassFish autodeploy klasorune kopyala
COPY --from=builder /build/target/takvimapp.war \
     $GLASSFISH_HOME/glassfish/domains/domain1/autodeploy/ROOT.war

# GlassFish varsayilan karsilama sayfasini sil (uygulamamiz /'da acilabilsin diye)
RUN rm -f $GLASSFISH_HOME/glassfish/domains/domain1/docroot/index.html

# Admin Console'a Docker disindan erisim icin Secure Admin'i aktiflestir ve sifreyi 'admin' yap
# Ayni zamanda HTTP listener'larin uri-encoding'ini UTF-8 yap (Türkce karakter fix)
RUN asadmin start-domain domain1 && \
    echo "AS_ADMIN_PASSWORD=" > /tmp/pwd.txt && \
    echo "AS_ADMIN_NEWPASSWORD=admin" >> /tmp/pwd.txt && \
    asadmin --user admin --passwordfile /tmp/pwd.txt change-admin-password && \
    echo "AS_ADMIN_PASSWORD=admin" > /tmp/pwd.txt && \
    asadmin --user admin --passwordfile /tmp/pwd.txt enable-secure-admin && \
    asadmin --user admin --passwordfile /tmp/pwd.txt \
        set configs.config.server-config.network-config.protocols.protocol.http-listener-1.http.uri-encoding=UTF-8 && \
    asadmin --user admin --passwordfile /tmp/pwd.txt \
        set configs.config.server-config.network-config.protocols.protocol.http-listener-2.http.uri-encoding=UTF-8 && \
    asadmin stop-domain domain1 && \
    rm /tmp/pwd.txt

# Admin port: 4848, HTTP port: 8080
EXPOSE 8080 4848

# GlassFish'i foreground'da baslat
CMD ["asadmin", "start-domain", "--verbose", "domain1"]
