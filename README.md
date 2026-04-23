# Project Description

* * *

### Добро пожаловать в удивительный мир **Rangiffler**!

Сервис для путешествий, вдохновленный духом открытий и любовью к новым маршрутам.

Почему именно **Rangiffler**?

Все просто: в названии соединились слово **rangifer** - научное название северного оленя - и идея яркого travel-сервиса, в котором каждое путешествие превращается в историю.

- С **Rangiffler** можно сохранять свои поездки по всему миру и делиться фотографиями из каждой точки маршрута.
- Каждая загруженная фотография становится частью вашей личной карты путешествий.
- Шумные мегаполисы, уютные улочки, маленькие города и далекие уголки природы - у каждого места может остаться свой след в вашей истории.
- А путешествовать можно не только в одиночку: добавляйте друзей и следите за их приключениями.
- Вы сможете смотреть их фотографии, поддерживать новые поездки и отправлять запросы в друзья прямо внутри сервиса.

Кто знает - возможно, именно здесь вы найдете вдохновение для следующего маршрута или поделитесь собственными travel-находками!

### **Но это еще не все!**

В Rangiffler есть и особая атмосфера - взгляд на путешествия с легкой долей фантазии и фирменного настроения проекта.

_**Rangifer**_ - это родовое название северного оленя.

_**Rangiffler**_ - это уже больше, чем просто имя. Это образ сервиса, в котором путешествия, воспоминания и открытия собираются в одном месте.

Так **Rangiffler** становится не просто приложением для хранения фотографий, а пространством для личных маршрутов, впечатлений и новых точек на карте.

Мы хотим, чтобы сервис был удобным для всех, кто любит открывать мир, сохранять моменты и делиться ими с другими.

С **Rangiffler** каждый может почувствовать себя настоящим исследователем мира! ✨

<img src="rangiffler.png" width="800">

# Оглавление
- [Используемые технологии](#используемые_технологии)
- [Архитектура приложения](#архитектура_приложения)
- [Список портов приложения](#список_портов_приложения)
- [Минимальные предусловия для работы с проектом Rangiffler](#минимальные_предусловия_для_работы_с_проектом_rangiffler)
- [Запуск приложения локально в IDE](#запуск_приложения_в_ide)
- [Запуск приложения в Docker](#запуск_приложения_в_docker)
- [Запуск локального тестового окружения 'Selenoid / Allure-docker-server' в Docker](#запуск_тестов_локально)
- [Создание своего Docker Repository для форка Rangiffler и сборка своих docker-контейнеров](#создание_своего_docker_repository_для_форка_Rangiffler_и_сборка_своих_docker_контейнеров)
- [Пример тестового отчета](#пример_тестового_отчета)

<a name="используемые_технологии"></a>
# Используемые технологии

- [Spring Authorization Server](https://spring.io/projects/spring-authorization-server)
- [Spring OAuth 2.0 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Spring Web](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html#spring-web)
- [Spring Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Spring gRPC](https://yidongnan.github.io/grpc-spring-boot-starter/en/server/getting-started.html)
- [Apache Kafka](https://developer.confluent.io/quickstart/kafka-docker/)
- [Docker](https://www.docker.com/resources/what-container/)
- [Docker-compose](https://docs.docker.com/compose/)
- [MySQL](https://www.mysql.com/)
- [React](https://ru.reactjs.org/docs/getting-started.html)
- [JUnit 5 (Extensions, Resolvers, etc)](https://junit.org/junit5/docs/current/user-guide/)
- [Allure](https://docs.qameta.io/allure/)
- [Selenide](https://selenide.org/)
- [Java 21](https://www.oracle.com/java/technologies/downloads/#java21)
- [Gradle 9.1.0](https://docs.gradle.org/9.1.0/release-notes.html)
- И многое другое!

<a name="архитектура_приложения"></a>
# Архитектура приложения

Приложение Rangiffler построено на основе микросервисной архитектуры, среди звеньев которой можно выделить:
1. **AUTH** - аутентификация и авторизация (*backend*).
2. **GATEWAY** - связывание (прокси) клиента с необходимыми микросервисами (*backend*).
3. **USERDATA** - информация о пользователе: как личные данные, так и список друзей (*backend*).
4. **GEO** - данные о странах мира (*backend*).
5. **PHOTO** - сведения о фотографиях пользователей (*backend*).
6. **FRONTEND** - интерфейс приложения, с которым взаимодействует пользователь (*frontend*).

![Архитектура приложения](images/architecture.png)

<a name="список_портов_приложения"></a>
# Список портов приложения

|    Сервис    |            Порт             |
|:------------:|:---------------------------:|
|     AUTH     |        9000 (server)        |
|   GATEWAY    |        8080 (server)        |
|   USERDATA   | 8095 (server), 8096 (grpc)  |
|     GEO      | 8091 (server), 8092 (grpc)  |
|    PHOTO     | 8093 (server), 8094 (grpc)  |
|   FRONTEND   |         80 (server)         |
|  ZOOKEEPER   |        2181 (server)        |
|    KAFKA     |        9092 (server)        |


<a name="минимальные_предусловия_для_работы_с_проектом_rangiffler"></a>
# Минимальные предусловия для работы с проектом Rangiffler

#### 0. Если у вас ОС Windows

Во-первых, и в-главных, необходимо использовать [bash terminal](https://www.geeksforgeeks.org/working-on-git-bash/), а
не powershell.
[Полезное и короткое видео о git bash](https://www.youtube.com/watch?v=zM9Mb-otqww)
Обязательно добавьте bash терминал в [качестве терминала в вашей IDE (IDEA, PyCharm)](https://stackoverflow.com/questions/20573213/embed-git-bash-in-pycharm-as-external-tool-and-work-with-it-in-pycharm-window-w)
Во-вторых, если у вас что-то не работает - пишите в TG чат группы - будем вместе дополнять README, т.к. изначально
проект разработан под nix

#### 1. Установить docker (Если не установлен)

Мы будем использовать docker для БД (MySQL), кроме того, будем запускать микросервисы в едином docker network при
помощи docker-compose

[Установка на Windows](https://docs.docker.com/desktop/install/windows-install/)

[Установка на Mac](https://docs.docker.com/desktop/install/mac-install/) (Для ARM и Intel разные пакеты)

[Установка на Linux](https://docs.docker.com/desktop/install/linux-install/)

После установки и запуска docker daemon необходимо убедиться в работе команд docker, например `docker -v`:

```posh
User-MacBook-Pro ~ % docker -v
Docker version 28.3.2, build 578ccf607d
```

#### 2. Спуллить контейнер mysql:8.4.7, zookeeper и kafka версии 7.3.2

```posh
docker pull mysql:8.4.7
docker pull confluentinc/cp-zookeeper:7.3.2
docker pull confluentinc/cp-kafka:7.3.2
```

После `pull` вы увидите спуленный image командой `docker images`

```posh
mashlemin@MacBook-Air-Maxim rangiffler-master % docker images            
REPOSITORY                 TAG              IMAGE ID       CREATED         SIZE
mysql                      8.4.7            0426ec38c7a1   3 months ago    1.08GB
confluentinc/cp-kafka      7.3.2            724faab73e5a   3 years ago      1.32GB
confluentinc/cp-zookeeper  7.3.2            5971e800825c   3 years ago      1.32GB

```

#### 3. Создать volume для сохранения данных из БД в docker на вашем компьютере

```posh
docker volume create rangiffler
```

#### 4. Запустить БД, zookeeper и kafka 3-мя последовательными командами:

Запустив скрипт (Для Windows необходимо использовать bash terminal: gitbash, cygwin или wsl)

```posh
User-MacBook-Pro  rangiffler-master % bash localenv.sh
```

Или выполнив последовательно команды, для *nix:

```posh
docker run --name rangiffler-all-db -p 3306:3306 -e MYSQL_ROOT_PASSWORD=secret -v rangiffler:/var/lib/mysql -d mysql:8.4.7

docker run --name=zookeeper -e ZOOKEEPER_CLIENT_PORT=2181 -p 2181:2181 -d confluentinc/cp-zookeeper:7.3.2

docker run --name=kafka -e KAFKA_BROKER_ID=1 \
-e KAFKA_ZOOKEEPER_CONNECT=$(docker inspect zookeeper --format='{{ .NetworkSettings.Networks.bridge.IPAddress }}'):2181 \
-e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
-e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
-e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 \
-e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
-p 9092:9092 -d confluentinc/cp-kafka:7.3.2
```

Для Windows (Необходимо использовать bash terminal: gitbash, cygwin или wsl):

```posh
docker run --name rangiffler-all-db -p 3306:3306 -e MYSQL_ROOT_PASSWORD=secret -v rangiffler:/var/lib/mysql -d mysql:8.4.7

docker run --name=zookeeper -e ZOOKEEPER_CLIENT_PORT=2181 -p 2181:2181 -d confluentinc/cp-zookeeper:7.3.2

docker run --name=kafka -e KAFKA_BROKER_ID=1 -e KAFKA_ZOOKEEPER_CONNECT=$(docker inspect zookeeper --format="{{ .NetworkSettings.IPAddress }}"):2181 -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 -p 9092:9092 -d confluentinc/cp-kafka:7.3.2
```

[Про IP zookeeper](https://github.com/confluentinc/cp-docker-images/issues/801#issuecomment-692085103)

Если вы используете Windows и контейнер с БД не стартует с ошибкой в логе:

```
server started
/usr/local/bin/docker-entrypoint.sh: running /docker-entrypoint-initdb.d/init-database.sh
/usr/local/bin/docker-entrypoint.sh: /docker-entrypoint-initdb.d/init-database.sh: /bin/bash^M: bad interpreter: No such file or directory
```

То необходимо выполнить следующие команды в каталоге /mysql/script :

```
sed -i -e 's/\r$//' init-database.sh
chmod +x init-database.sh
```

#### 5. Установить Java версии 21. Это необходимо, т.к. проект использует синтаксис Java 21

Версию установленной Java необходимо проверить командой `java -version`

```posh
User-MacBook-Pro ~ % java -version
openjdk version "21.0.1" 2023-10-17 LTS
OpenJDK Runtime Environment Temurin-21.0.1+12 (build 21.0.1+12-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.1+12 (build 21.0.1+12-LTS, mixed mode)
```

Если у вас несколько версий Java одновременно - то хотя бы одна из них должна быть 21
Если java не установлена вовсе, то рекомендую установить OpenJDK (например,
из https://adoptium.net/en-GB/temurin/releases/)

#### 6. Установить пакетый менеджер для сборки front-end npm

[Инструкция](https://docs.npmjs.com/downloading-and-installing-node-js-and-npm).
Рекомендованная версия Node.js - 22.6.0

<a name="запуск_приложения_в_ide"></a>
# Запуск приложения локально в IDE

#### 1. Перейти в каталог rangiffler-gql-client

```posh
$ cd rangiffler-gql-client
```

#### 2. Запустить фронтенд (сначала обновить зависимости)

```posh
$ npm i
$ npm run dev
```

Фронт стартанет в твоем браузере на порту 3001: http://127.0.0.1:3001/

Обрати внимание: надо использовать именно 127.0.0.1, а не localhost, но даже если ты по ошибке перейдешь на localhost, front автоматически тебя перенаправит.

#### 3. Прописать run конфигурацию для всех сервисов rangiffler-* - Active profiles local

Для этого зайти в меню Run -> Edit Configurations -> выбрать main класс -> указать Active profiles: local
[Инструкция](https://stackoverflow.com/questions/39738901/how-do-i-activate-a-spring-boot-profile-when-running-from-intellij).

#### 4. Запустить сервис Rangiffler-auth c помощью gradle или командой Run в IDE:

- Запустить сервис auth

```posh
$ cd rangiffler-auth
$ gradle bootRun --args='--spring.profiles.active=local'
```

Или просто перейдя к main-классу приложения RangifflerAuthApplication выбрать run в IDEA (предварительно удостовериться что
выполнен предыдущий пункт)

#### 5. Запустить в любой последовательности другие сервисы: rangiffler-geo, rangiffler-gateway, rangiffler-photo, rangiffler-userdata

<a name="запуск_приложения_в_docker"></a>
# Запуск приложения в Docker:

#### 1. Создать бесплатную учетную запись на https://hub.docker.com/ (если отсутствует)

#### 2. Создать в настройках своей учетной записи access_token

[Инструкция](https://docs.docker.com/docker-hub/access-tokens/).

#### 3. Выполнить docker login с созданным access_token (в инструкции это описано)

#### 4. Прописать в etc/hosts элиас для Docker-имени

#### - frontend:  127.0.0.1 frontend.rangiffler.dc,
#### - auth:      127.0.0.1 auth.rangiffler.dc
#### - gateway:   127.0.0.1 gateway.rangiffler.dc

```posh
##
# Host Database
#
# localhost is used to configure the loopback interface
# when the system is booting.  Do not change this entry.
##
127.0.0.1       localhost
127.0.0.1       frontend.rangiffler.dc
127.0.0.1       auth.rangiffler.dc
127.0.0.1       gateway.rangiffler.dc
```

#### 5. Перейти в корневой каталог проекта

```posh
$ cd rangiffler
```

#### 6. Запустить все сервисы

```posh
$ bash docker-compose-dev.sh
```
Текущая версия `docker-compose-dev.sh` **удалит все запущенные Docker контейнеры в системе**, поэтому если у вас есть созданные контейнеры для других проектов - отредактируйте строку `docker rm $(docker ps -a -q)`, чтобы включить в grep только те контейнеры, что непосредственно относятся к rangiffler.

Rangiffler при запуске в докере будет работать для вас по адресу http://frontend.rangiffler.dc:80, этот порт НЕ НУЖНО указывать в браузере, таким образом переходить напрямую по ссылке http://frontend.rangiffler.dc

GraphiQL интерфейс сервиса rangiffler-gateway доступен по адресу: http://gateway.rangiffler.dc:8080/graphiql (в РФ работает с VPN)

<a name="запуск_Selenoid_Allure_локально"></a>
# Запуск локального тестового окружения 'Selenoid / Allure-docker-server' в Docker:
```sh
  bash docker-compose-tests-local-env.sh # MacOs
```
UI будет доступен по ссылке
- Selenoid UI http://127.0.0.1:9091/#/
- Allure UI http://127.0.0.1:5252/

<a name="создание_своего_docker_repository_для_форка_Rangiffler_и_сборка_своих_docker_контейнеров"></a>
## Создание своего Docker Repository для форка Rangiffler и сборка своих docker-контейнеров

#### 1. Войти в свою учетную запись на https://hub.docker.com/ и последовательно создать публичные репозитории

- rangiffler-gql-client-docker
- rangiffler-userdata-docker
- rangiffler-photo-docker
- rangiffler-gateway-docker
- rangiffler-geo-docker
- rangiffler-auth-docker

Допустим, что ваш username на https://hub.docker.com - *foobazz*

#### 2. заменить в файле docker.properties (в корне проекта) IMAGE_PREFIX=7423848291787895 на IMAGE_PREFIX=foobazz

- где foobazz - ваш юзернэйм на https://hub.docker.com/

#### 3. заменить в файле build.gradle (в корне проекта) dockerHubName = "7423848291787895" на dockerHubName = "foobazz"

- где foobazz - ваш юзернэйм на https://hub.docker.com/

#### 4. Перейти в корневой каталог проекта

```posh
$ cd rangiffler
```

#### 5. Собрать все images, запушить и запустить rangiffler одной командой:

```posh
$ bash docker-compose-dev.sh push
```

# Запуск e2e тестов в Docker network изолированно Rangiffler в докере:

#### 1. Перейти в корневой каталог проекта

```posh
$ cd rangiffler
```

#### 2. Запустить все сервисы и тесты:

```posh
$ bash docker-compose-e2e.sh
```

#### 3. Selenoid UI доступен по адресу: http://127.0.0.1:9091/

#### 4. Allure UI доступен по адресу: http://127.0.0.1:5252/

#### 5. Allure report доступен по адресу: http://127.0.0.1:5252/allure-docker-service-ui/projects/rangiffler-clatto/reports/latest/index.html

<a name="пример_тестового_отчета"></a>
# Пример тестового отчета

<img src="images/allure_report_1.png" width="800">

<img src="images/allure_report_2.png" width="800">

<img src="images/allure_report_3.png" width="800">

<img src="images/allure_report_4.png" width="800">

<img src="images/allure_report_5.png" width="800">
