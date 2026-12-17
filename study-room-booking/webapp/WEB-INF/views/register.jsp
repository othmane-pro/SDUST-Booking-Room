<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Register"/>
  <jsp:param name="active" value="register"/>
</jsp:include>

<div class="page-banner mine">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb"><a href="${ctx}/home">Home</a> &gt; Register</nav>
    <h1>Create your account</h1>
  </div>
</div>

<section>
  <div class="wrap narrow">
    <%-- HTML5 validation: required, pattern, type=email, minlength. js/app.js adds
         the "passwords match" check and shows the messages next to each field. --%>
    <form class="form card-form" id="register-form" action="${ctx}/register" method="post" data-validate>
      <c:if test="${not empty errors}">
        <div class="alert error" role="alert">
          <p>Please fix the following:</p>
          <ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul>
        </div>
      </c:if>

      <label for="r-username">Student ID</label>
      <input type="text" id="r-username" name="username" required pattern="\d{12}" inputmode="numeric"
             maxlength="12" title="12 digits, e.g. 202301010199" placeholder="12 digits"
             value="<c:out value='${param.username}'/>">
      <small class="field-error" aria-live="polite"></small>

      <label for="r-name">Full name</label>
      <input type="text" id="r-name" name="fullName" required minlength="2" maxlength="40" autocomplete="name"
             value="<c:out value='${param.fullName}'/>">
      <small class="field-error" aria-live="polite"></small>

      <label for="r-email">E-mail</label>
      <input type="email" id="r-email" name="email" required autocomplete="email" placeholder="name@stu.sdust.edu.cn"
             value="<c:out value='${param.email}'/>">
      <small class="field-error" aria-live="polite"></small>

      <div class="row">
        <div>
          <label for="r-password">Password</label>
          <input type="password" id="r-password" name="password" required minlength="6" autocomplete="new-password">
          <small class="field-error" aria-live="polite"></small>
        </div>
        <div>
          <label for="r-confirm">Repeat password</label>
          <input type="password" id="r-confirm" name="confirm" required minlength="6" autocomplete="new-password">
          <small class="field-error" aria-live="polite"></small>
        </div>
      </div>
      <meter id="pw-meter" min="0" max="4" value="0" aria-label="Password strength"></meter>
      <small id="pw-text" class="hint-small">Password strength</small>

      <button class="btn block" type="submit">Create account</button>
      <p class="hint">Already registered? <a href="${ctx}/login">Log in</a>.</p>
    </form>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
