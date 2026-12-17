<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="en_GB"/>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="About / Debug"/>
  <jsp:param name="active" value="debug"/>
</jsp:include>

<div class="page-banner mine">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb"><a href="${ctx}/home">Home</a> &gt; About / Debug</nav>
    <h1>About / Debug: what the server sees</h1>
  </div>
</div>

<section>
  <div class="wrap debug">
    <p class="lead">This page shows the HTTP request that reached <b>DebugServlet</b>, your cookies and your
      <code>HttpSession</code>. It was built at <fmt:formatDate value="${now}" pattern="HH:mm:ss, d MMMM yyyy"/>.</p>

    <div class="debug-grid">
      <article class="panel-box">
        <h2 class="h3">1. Request line and server</h2>
        <table class="data kv">
          <c:forEach var="e" items="${info}">
            <tr><th scope="row">${e.key}</th><td><c:out value="${e.value}"/></td></tr>
          </c:forEach>
        </table>
        <h3 class="h4">Try GET and POST</h3>
        <div class="btn-row">
          <form action="${ctx}/debug" method="get" class="inline">
            <input type="hidden" name="demo" value="sent-with-GET">
            <button class="btn small" type="submit">Send GET (data in URL)</button>
          </form>
          <form action="${ctx}/debug" method="post" class="inline">
            <input type="hidden" name="demo" value="sent-with-POST">
            <button class="btn small gold" type="submit">Send POST (data in body)</button>
          </form>
        </div>
        <c:if test="${not empty paramValues}">
          <h3 class="h4">Parameters received</h3>
          <ul class="mono">
            <c:forEach var="p" items="${paramValues}">
              <li><c:out value="${p.key}"/> = <c:forEach var="v" items="${p.value}" varStatus="s"><c:out value="${v}"/>${s.last ? '' : ', '}</c:forEach></li>
            </c:forEach>
          </ul>
        </c:if>
      </article>

      <article class="panel-box">
        <h2 class="h3">2. Request headers</h2>
        <table class="data kv">
          <c:forEach var="h" items="${headers}">
            <tr><th scope="row">${h.key}</th><td class="mono"><c:out value="${h.value}"/></td></tr>
          </c:forEach>
        </table>
      </article>

      <article class="panel-box">
        <h2 class="h3">3. Cookies sent by the browser</h2>
        <c:choose>
          <c:when test="${empty cookie}"><p>No cookies yet.</p></c:when>
          <c:otherwise>
            <table class="data kv">
              <thead><tr><th scope="col">Name</th><th scope="col">Value</th><th scope="col">Used for</th></tr></thead>
              <c:forEach var="ck" items="${cookie}">
                <tr>
                  <th scope="row">${ck.key}</th>
                  <td class="mono"><c:out value="${ck.value.value}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${ck.key == 'JSESSIONID'}">Session id (set by Tomcat, HttpOnly)</c:when>
                      <c:when test="${ck.key == 'rememberUser'}">"Remember me" user ID (7 days)</c:when>
                      <c:when test="${ck.key == 'lastRoom'}">Last room you opened (30 days)</c:when>
                      <c:when test="${ck.key == 'theme'}">Colour theme (1 year)</c:when>
                      <c:otherwise>-</c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
            </table>
          </c:otherwise>
        </c:choose>
        <p class="hint-small">The browser only sends the name and value. Expiry, path and HttpOnly stay in the browser.</p>
      </article>

      <article class="panel-box">
        <h2 class="h3">4. HttpSession</h2>
        <c:choose>
          <c:when test="${empty pageContext.session}"><p>No session.</p></c:when>
          <c:otherwise>
            <table class="data kv">
              <tr><th scope="row">Session ID</th><td class="mono">${pageContext.session.id}</td></tr>
              <tr><th scope="row">New in this request?</th><td>${pageContext.session['new'] ? 'yes' : 'no'}</td></tr>
              <tr><th scope="row">Created</th><td><fmt:formatDate value="${sessionCreated}" type="both" dateStyle="medium" timeStyle="medium"/></td></tr>
              <tr><th scope="row">Last request</th><td><fmt:formatDate value="${sessionLastAccess}" type="both" dateStyle="medium" timeStyle="medium"/></td></tr>
              <tr><th scope="row">Timeout</th><td><fmt:formatNumber value="${pageContext.session.maxInactiveInterval / 60}" maxFractionDigits="0"/> minutes without a request (web.xml)</td></tr>
              <tr><th scope="row">ID from cookie / URL</th><td>${sessionFromCookie} / ${sessionFromUrl}</td></tr>
              <tr><th scope="row">Logged-in user</th>
                <td><c:choose>
                  <c:when test="${not empty sessionScope.user}"><c:out value="${sessionScope.user.fullName}"/> (${sessionScope.user.role})</c:when>
                  <c:otherwise>nobody</c:otherwise>
                </c:choose></td></tr>
              <tr><th scope="row">Booking cart</th><td>${empty sessionScope.cart ? 0 : sessionScope.cart.size()} item(s)</td></tr>
              <tr><th scope="row">Attribute names</th><td class="mono">
                <c:forEach var="n" items="${sessionNames}" varStatus="s">${n}${s.last ? '' : ', '}</c:forEach></td></tr>
            </table>
          </c:otherwise>
        </c:choose>
      </article>

      <article class="panel-box wide">
        <h2 class="h3">5. HTTP status codes used in this application</h2>
        <table class="data">
          <thead><tr><th scope="col">Code</th><th scope="col">When</th><th scope="col">Try it</th></tr></thead>
          <tbody>
            <c:forEach var="code" items="${codes}">
              <tr><td><b>${code[0]}</b></td><td>${code[1]}</td><td class="mono"><c:out value="${code[2]}"/></td></tr>
            </c:forEach>
          </tbody>
        </table>
        <h3 class="h4">Live check with jQuery AJAX</h3>
        <p>Click a button: jQuery calls the URL and shows the status code and the start of the answer.</p>
        <div class="btn-row" id="status-demo">
          <button class="btn small" data-url="${ctx}/api/availability?roomId=A102">400 (no date)</button>
          <button class="btn small" data-url="${ctx}/api/availability?roomId=Z999&amp;date=2026-01-01">404 (unknown room)</button>
          <button class="btn small" data-url="${ctx}/room?id=Z999">404 (page)</button>
          <button class="btn small" data-url="${ctx}/logout">405 (GET /logout)</button>
          <button class="btn small" data-url="${ctx}/rooms">200 (rooms)</button>
        </div>
        <pre id="status-out" class="mono out" aria-live="polite">Result appears here.</pre>
        <h3 class="h4">Redirect or forward?</h3>
        <ul>
          <li><b>Forward</b> (<code>RequestDispatcher.forward</code>): the servlet hands the same request to a JSP on the server. The URL stays <code>/rooms</code>, request attributes are kept. Used to show every page.</li>
          <li><b>Redirect</b> (<code>response.sendRedirect</code>): the server answers 302 with a <code>Location</code> header and the browser sends a new GET. Used after login, logout and every booking POST (Post/Redirect/Get), so pressing F5 never books twice.</li>
        </ul>
      </article>
    </div>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
