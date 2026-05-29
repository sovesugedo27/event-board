# JavaPro Event Board

Проєкт дозволяє створювати заходи і реєструвати студентів на ці заходи.

## Технології

- Java 21
- Maven
- Servlet
- JSP
- JDBC
- PostgreSQL
- JUnit 5
- Tomcat

Я використовував Tomcat 9, бо він встановлений у мене локально:

```text
D:\apache-tomcat-9.0.117
```

Тому в коді використовується `javax.servlet`.

## Що є в проєкті

- сторінка зі списком майбутніх заходів
- форма для створення нового заходу
- сторінка одного заходу
- список зареєстрованих студентів
- форма реєстрації студента на захід
- перевірка, щоб не можна було зареєструватися, якщо місць вже немає

## Структура проєкту

```text
src/main/java/eventboard/model
```

Класи `Event`, `Participant`, `EventSummary`.

```text
src/main/java/eventboard/repository
```

Робота з базою даних через JDBC.

```text
src/main/java/eventboard/service
```

Бізнес-логіка.

```text
src/main/java/eventboard/web
```

Сервлети.

```text
src/main/webapp/WEB-INF/views
```

JSP-сторінки.

## База даних

У проєкті використовується PostgreSQL.

Потрібно створити базу даних:

```sql
CREATE DATABASE event_board;
```

У коді підключення знаходиться в класі:

```text
src/main/java/eventboard/config/DbUtil.java
```

Поточні налаштування:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/event_board";
private static final String USER = "postgres";
private static final String PASSWORD = "postgres";
```

Якщо у вас інший пароль від PostgreSQL, треба змінити `PASSWORD`.

Таблиці створюються автоматично при запуску додатка:

- `events`
- `participants`

## Збірка

У папці проєкту треба виконати:

```powershell
mvn clean package
```

Після цього в папці `target` з'явиться файл:

```text
event-board.war
```

## Як запустити

Скопіювати WAR у Tomcat:

```powershell
Copy-Item target\event-board.war D:\apache-tomcat-9.0.117\webapps\
```

Запустити Tomcat:

```powershell
D:\apache-tomcat-9.0.117\bin\startup.bat
```

Відкрити в браузері:

```text
http://localhost:8080/event-board/events
```

## Тести

Запуск тестів:

```powershell
mvn test
```

Тестується клас `EventService`, особливо логіка реєстрації студента на захід.

## Примітка

Після POST-запитів використовується redirect, щоб при оновленні сторінки форма не відправлялась повторно.
