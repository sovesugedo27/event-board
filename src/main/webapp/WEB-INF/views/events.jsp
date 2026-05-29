<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Event Board</title>
</head>
<body>
<h1>Event Board</h1>

<c:if test="${param.created == 'true'}">
    <p>Захід успішно створено.</p>
</c:if>

<c:if test="${not empty error}">
    <p><b>Помилка:</b> ${error}</p>
</c:if>

<h2>Майбутні заходи</h2>

<c:choose>
    <c:when test="${empty events}">
        <p>Поки немає майбутніх заходів.</p>
    </c:when>
    <c:otherwise>
        <table border="1" cellpadding="8" cellspacing="0">
            <tr>
                <th>Назва</th>
                <th>Дата</th>
                <th>Учасників</th>
                <th>Вільні місця</th>
                <th>Дія</th>
            </tr>
            <c:forEach var="summary" items="${events}">
                <tr>
                    <td>${summary.event.title}</td>
                    <td>${summary.event.eventDate}</td>
                    <td>${summary.count} / ${summary.event.maxSeats}</td>
                    <td>${summary.free}</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/event?id=${summary.event.id}">
                            Деталі
                        </a>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<hr>

<h2>Створити захід</h2>

<form method="post" action="${pageContext.request.contextPath}/events">
    <p>
        <label>Назва:</label><br>
        <input type="text" name="title" maxlength="255" required value="${titleValue}">
    </p>

    <p>
        <label>Дата:</label><br>
        <input type="date" name="eventDate" min="${today}" required value="${dateValue}">
    </p>

    <p>
        <label>Кількість місць:</label><br>
        <input type="number" name="maxSeats" min="1" required value="${maxSeatsValue}">
    </p>

    <button type="submit">Додати захід</button>
</form>
</body>
</html>
