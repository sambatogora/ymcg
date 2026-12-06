# Aperçu des POM — avant (projet 1) / après (projet 2)

Les fichiers complets sont dans les deux zips. Les commentaires `⚠` du projet 1 signalent les problèmes ;
dans le projet 2, les applications ne contiennent plus aucune version de librairie.

## Projet 1 (legacy) — compte-service/pom.xml (mono-module)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- ⚠ Version de Spring Boot écrite ici (endroit n°1 sur 3 dans ce lab) -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.3.0.RELEASE</version>
        <relativePath/>
    </parent>

    <groupId>com.bank.compte</groupId>
    <artifactId>compte-service</artifactId>
    <version>1.4.2-SNAPSHOT</version>
    <name>compte-service (legacy, mono-module)</name>

    <properties>
        <java.version>1.8</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <!-- ⚠ Version recopiée en dur alors que Spring Boot 2.3.0 la gère déjà (2.11.0).
               Le jour où Spring Boot monte de version, cette ligne bloque Jackson en 2.11.0. -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.11.0</version>
        </dependency>

        <!-- ⚠ Spring Boot 2.3.0 gère commons-lang3 3.10 : ce projet la RÉTROGRADE en 3.9. -->
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
            <version>3.9</version>
        </dependency>

        <!-- ⚠ Non gérée par Spring Boot : chaque projet choisit sa version (ici 28.2-jre). -->
        <dependency>
            <groupId>com.google.guava</groupId>
            <artifactId>guava</artifactId>
            <version>28.2-jre</version>
        </dependency>

        <!-- ⚠ Lombok en dur (1.18.12) -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.12</version>
            <scope>provided</scope>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
            <exclusions>
                <exclusion>
                    <groupId>org.junit.vintage</groupId>
                    <artifactId>junit-vintage-engine</artifactId>
                </exclusion>
            </exclusions>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## Projet 1 (legacy) — virement-service/pom.xml (racine multi-module, import du BOM)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!--
        Ce projet n'hérite PAS de spring-boot-starter-parent : il importe le BOM Spring Boot.
        Conséquence : il doit recopier lui-même la config des plugins (compilateur, surefire, repackage...).
    -->
    <groupId>com.bank.virement</groupId>
    <artifactId>virement-service</artifactId>
    <version>3.1.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    <name>virement-service (legacy, multi-module)</name>

    <modules>
        <module>virement-api</module>
        <module>virement-domain</module>
        <module>virement-app</module>
    </modules>

    <properties>
        <maven.compiler.source>1.8</maven.compiler.source>
        <maven.compiler.target>1.8</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>

        <!-- ⚠ Version de Spring Boot écrite ici (endroit n°2 sur 3 dans ce lab) -->
        <spring-boot.version>2.3.0.RELEASE</spring-boot.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>

            <dependency>
                <groupId>com.bank.virement</groupId>
                <artifactId>virement-api</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.bank.virement</groupId>
                <artifactId>virement-domain</artifactId>
                <version>${project.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <!-- ⚠ Versions de plugins recopiées à la main (un import de BOM n'apporte PAS la config des plugins) -->
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.8.1</version>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                    <version>2.22.2</version>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-jar-plugin</artifactId>
                    <version>3.2.0</version>
                </plugin>
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <version>${spring-boot.version}</version>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
```

## Projet 1 (legacy) — virement-service/virement-api/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.bank.virement</groupId>
        <artifactId>virement-service</artifactId>
        <version>3.1.0-SNAPSHOT</version>
    </parent>

    <artifactId>virement-api</artifactId>
    <name>virement-api (contrats d'échange)</name>

    <dependencies>
        <!-- ⚠ Gérée par le BOM Spring Boot, mais recopiée en dur -->
        <dependency>
            <groupId>javax.validation</groupId>
            <artifactId>validation-api</artifactId>
            <version>2.0.1.Final</version>
        </dependency>

        <!-- ⚠ Jackson en dur, dans un deuxième projet -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-annotations</artifactId>
            <version>2.11.0</version>
        </dependency>

        <!-- ⚠ Lombok en 1.18.10 ici, 1.18.12 dans compte-service et releves-batch -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.10</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>
</project>
```

## Projet 2 — bank-platform/bank-platform-parent/pom.xml (LA plateforme)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- ============================================================================================
         (1) LE SEUL ENDROIT OÙ LA VERSION DE SPRING BOOT EST ÉCRITE.
             Corriger une CVE de Spring Boot = changer cette ligne, publier une nouvelle version de la
             plateforme, puis monter la version du <parent> dans chaque application.
             Hériter de spring-boot-starter-parent apporte aussi : le niveau Java (java.version),
             l'UTF-8, -parameters, l'exécution "repackage" et la gestion des versions de plugins.
         ============================================================================================ -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.16</version>
        <relativePath/>
    </parent>

    <groupId>com.bank.platform</groupId>
    <artifactId>bank-platform-parent</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    <name>Bank Platform :: Parent</name>
    <description>POM parent commun des applications Spring Boot de la banque : versions, plugins, règles de build.</description>

    <properties>
        <!-- (2) Socle -->
        <java.version>25</java.version>

        <!-- Version de la plateforme, utilisée pour gérer les starters internes.
             Doit rester égale à <version> ci-dessus (contrôlé au build par la règle "check-platform-version"). -->
        <bank-platform.version>1.0.0</bank-platform.version>

        <!-- (3) Librairies que Spring Boot NE gère PAS : la plateforme fixe leur version pour tout le monde -->
        <commons-io.version>2.22.0</commons-io.version>
        <guava.version>33.8.0-jre</guava.version>

        <!-- (4) Surcharges de versions que Spring Boot gère déjà, pour corriger une CVE sans attendre Spring Boot.
                 Le nom de la propriété est celui de l'annexe "Version Properties" de la doc Spring Boot.
                 CVE-2025-48924 : commons-lang3 de 3.0 à 3.17.x (ClassUtils.getClass -> StackOverflowError).
                 Spring Boot 3.5.16 gère 3.17.0 ; la correction est en 3.18.0. -->
        <commons-lang3.version>3.18.0</commons-lang3.version>
        <!-- Exemple, à décommenter si un scanner signale Tomcat :
        <tomcat.version>10.1.xx</tomcat.version>
        -->

        <!-- (5) Artifactory : URL de base, surchargeable avec -Dartifactory.url=... -->
        <artifactory.url>https://artifactory.example.bank/artifactory</artifactory.url>
    </properties>

    <dependencyManagement>
        <dependencies>
            <!-- Librairies tierces non gérées par Spring Boot -->
            <dependency>
                <groupId>commons-io</groupId>
                <artifactId>commons-io</artifactId>
                <version>${commons-io.version}</version>
            </dependency>
            <dependency>
                <groupId>com.google.guava</groupId>
                <artifactId>guava</artifactId>
                <version>${guava.version}</version>
            </dependency>

            <!-- Starters internes de la plateforme : une application les ajoute SANS version si elle en a besoin -->
            <dependency>
                <groupId>com.bank.platform</groupId>
                <artifactId>bank-audit-spring-boot-starter</artifactId>
                <version>${bank-platform.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <!-- Depuis le JDK 23, javac n'exécute plus par défaut les processeurs d'annotations trouvés dans
                     le classpath : on les déclare explicitement. Les versions viennent du dependencyManagement
                     de Spring Boot (pas de version écrite ici). -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <configuration>
                        <annotationProcessorPathsUseDepMgmt>true</annotationProcessorPathsUseDepMgmt>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                            </path>
                            <path>
                                <groupId>org.springframework.boot</groupId>
                                <artifactId>spring-boot-configuration-processor</artifactId>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>

        <plugins>
            <!-- Règles de build appliquées à TOUTES les applications qui héritent de ce parent -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-enforcer-plugin</artifactId>
                <executions>
                    <execution>
                        <id>bank-platform-rules</id>
                        <goals>
                            <goal>enforce</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <requireMavenVersion>
                                    <version>[3.6.3,)</version>
                                </requireMavenVersion>
                                <requireJavaVersion>
                                    <version>[25,)</version>
                                </requireJavaVersion>
                                <!-- Une même dépendance déclarée deux fois dans un POM -->
                                <banDuplicatePomDependencyVersions/>
                                <!-- Garde-fous sécurité : le build échoue si ces versions arrivent, même en transitif -->
                                <bannedDependencies>
                                    <excludes>
                                        <!-- Log4Shell et suivantes (CVE-2021-44228, -45046, -44832) -->
                                        <exclude>org.apache.logging.log4j:log4j-core:[,2.17.1)</exclude>
                                        <!-- Log4j 1.x : fin de vie, plus de correctifs -->
                                        <exclude>log4j:log4j</exclude>
                                        <!-- CVE-2025-48924 -->
                                        <exclude>org.apache.commons:commons-lang3:[,3.18.0)</exclude>
                                        <!-- CVE-2021-29425 (< 2.7) et CVE-2024-47554 (< 2.14.0) -->
                                        <exclude>commons-io:commons-io:[,2.14.0)</exclude>
                                        <!-- Résidus javax.* : interdits après la migration vers jakarta.* -->
                                        <exclude>javax.servlet:javax.servlet-api</exclude>
                                        <exclude>javax.persistence:javax.persistence-api</exclude>
                                        <exclude>javax.validation:validation-api</exclude>
                                    </excludes>
                                </bannedDependencies>
                            </rules>
                        </configuration>
                    </execution>

                    <!-- Contrôle propre à la plateforme (non hérité par les applications) :
                         bank-platform.version doit être égale à la version publiée. -->
                    <execution>
                        <id>check-platform-version</id>
                        <inherited>false</inherited>
                        <goals>
                            <goal>enforce</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <requireProperty>
                                    <property>bank-platform.version</property>
                                    <regex>\Q${project.version}\E</regex>
                                    <regexMessage>bank-platform.version (${bank-platform.version}) doit être égale à la version de la plateforme (${project.version}).</regexMessage>
                                </requireProperty>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>

    <!-- Publication : hérité par toutes les applications, plus besoin de le recopier -->
    <distributionManagement>
        <repository>
            <id>artifactory-releases</id>
            <url>${artifactory.url}/libs-release-local</url>
        </repository>
        <snapshotRepository>
            <id>artifactory-snapshots</id>
            <url>${artifactory.url}/libs-snapshot-local</url>
        </snapshotRepository>
    </distributionManagement>
</project>
```

## Projet 2 — bank-platform/bank-audit-spring-boot-starter/pom.xml (starter interne)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.bank.platform</groupId>
        <artifactId>bank-platform-parent</artifactId>
        <version>1.0.0</version>
        <relativePath>../bank-platform-parent/pom.xml</relativePath>
    </parent>

    <!-- Convention Spring Boot : un starter tiers ne commence pas par "spring-boot" ;
         module unique (auto-configuration + starter) nommé <nom>-spring-boot-starter. -->
    <artifactId>bank-audit-spring-boot-starter</artifactId>
    <name>Bank Platform :: Audit Starter</name>
    <description>Trace d'audit des requêtes HTTP avec identifiant de corrélation. Désactivable : bank.audit.enabled=false</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>

        <!-- Fournies par l'application web qui utilise le starter -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-web</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <scope>provided</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

## Projet 2 — applications/compte-service/pom.xml (mono-module migré)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- La seule version "technique" du projet : celle de la plateforme. -->
    <parent>
        <groupId>com.bank.platform</groupId>
        <artifactId>bank-platform-parent</artifactId>
        <version>1.0.0</version>
        <relativePath/>
    </parent>

    <groupId>com.bank.compte</groupId>
    <artifactId>compte-service</artifactId>
    <version>2.0.0-SNAPSHOT</version>
    <name>compte-service (migré, mono-module)</name>

    <!-- Aucune <version> ci-dessous : Spring Boot ou la plateforme les fournissent. -->
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <!-- Starter interne : ce projet choisit de l'activer -->
        <dependency>
            <groupId>com.bank.platform</groupId>
            <artifactId>bank-audit-spring-boot-starter</artifactId>
        </dependency>

        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId> <!-- version : surcharge de la plateforme (3.18.0) -->
        </dependency>
        <dependency>
            <groupId>com.google.guava</groupId>
            <artifactId>guava</artifactId>         <!-- version : plateforme -->
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>        <!-- version : Spring Boot -->
            <optional>true</optional>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## Projet 2 — applications/virement-service/pom.xml (racine multi-module migrée)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- Chaîne d'héritage : spring-boot-starter-parent -> bank-platform-parent -> virement-service -> modules -->
    <parent>
        <groupId>com.bank.platform</groupId>
        <artifactId>bank-platform-parent</artifactId>
        <version>1.0.0</version>
        <relativePath/>
    </parent>

    <groupId>com.bank.virement</groupId>
    <artifactId>virement-service</artifactId>
    <version>4.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    <name>virement-service (migré, multi-module)</name>

    <modules>
        <module>virement-api</module>
        <module>virement-domain</module>
        <module>virement-app</module>
    </modules>

    <!-- Ne reste ici que ce qui est propre au projet : les versions de SES modules.
         Plus de BOM Spring Boot à importer, plus de versions de plugins à recopier. -->
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.bank.virement</groupId>
                <artifactId>virement-api</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.bank.virement</groupId>
                <artifactId>virement-domain</artifactId>
                <version>${project.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

## Projet 2 — applications/virement-service/virement-api/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.bank.virement</groupId>
        <artifactId>virement-service</artifactId>
        <version>4.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>virement-api</artifactId>
    <name>virement-api (contrats d'échange)</name>

    <dependencies>
        <!-- MIGRATION : javax.validation:validation-api -> jakarta.validation:jakarta.validation-api -->
        <dependency>
            <groupId>jakarta.validation</groupId>
            <artifactId>jakarta.validation-api</artifactId>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-annotations</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```
