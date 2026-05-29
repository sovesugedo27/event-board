<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>${event.title} - Event Board</title>
</head>
<body>
<p>
    <a href="${pageContext.request.contextPath}/events">Назад до списку</a>
</p>

<h1>${event.title}</h1>

<p>Дата: ${event.eventDate}</p>
<p>Максимальна кількість місць: ${event.maxSeats}</p>
<p>Вільні місця: ${free}</p>

<c:if test="${param.registered == 'true'}">
    <p>Реєстрація пройшла успішно.</p>
</c:if>

<c:if test="${not empty error}">
    <p><b>Помилка:</b> ${error}</p>
</c:if>

<h2>Зареєстровані студенти</h2>

<c:choose>
    <c:when test="${empty participants}">
        <p>На цей захід ще ніхто не зареєструвався.</p>
    </c:when>
    <c:otherwise>
        <table border="1" cellpadding="8" cellspacing="0">
            <tr>
                <th>Ім'я</th>
                <th>Email</th>
            </tr>
            <c:forEach var="participant" items="${participants}">
                <tr>
                    <td>${participant.studentName}</td>
                    <td>${participant.studentEmail}</td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<hr>

<h2>Реєстрація</h2>

<c:choose>
    <c:when test="${free == 0}">
        <p>Усі місця вже зайняті.</p>
    </c:when>
    <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/event?id=${event.id}">
            <p>
                <label>Ім'я:</label><br>
                <input type="text" name="studentName" maxlength="255" required value="${studentNameValue}">
            </p>

            <p>
                <label>Email:</label><br>
                <input type="email" name="studentEmail" maxlength="255" required value="${studentEmailValue}">
            </p>

            <button type="submit">Зареєструватися</button>
        </form>
    </c:otherwise>
</c:choose>
</body>
</html>
