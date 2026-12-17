<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Error page for 403, 404, 405 and 500 (registered in web.xml). --%>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Error ${code}"/>
</jsp:include>

<section>
  <div class="wrap narrow error-box">
    <p class="big-code">${code}</p>
    <h1>
      <c:choose>
        <c:when test="${code == 403}">You may not open this page</c:when>
        <c:when test="${code == 404}">Page not found</c:when>
        <c:when test="${code == 405}">Method not allowed</c:when>
        <c:otherwise>Something went wrong</c:otherwise>
      </c:choose>
    </h1>
    <p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
    <p class="mono"><c:out value="${requestScope['jakarta.servlet.error.request_uri']}"/></p>
    <a class="btn" href="${ctx}/home">Back to the home page</a>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
