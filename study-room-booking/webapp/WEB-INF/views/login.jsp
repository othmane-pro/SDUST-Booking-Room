<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Log in"/>
  <jsp:param name="active" value="login"/>
</jsp:include>

<div class="login-wrap">
  <div class="login-art">
    <div class="txt">
      <img src="${ctx}/images/sdust-emblem.png" alt="SDUST emblem" width="90" height="90">
      <h2>Welcome to SDUST Study Room Booking</h2>
      <p>Log in with your campus account to book and manage study rooms.</p>
    </div>
  </div>
  <div class="login-box">
    <form class="form" id="login-form" action="${ctx}/login" method="post">
      <h1 class="h3">Log in</h1>
      <c:if test="${param.loggedOut == '1'}">
        <p class="alert info" role="status">You have logged out. Your session was closed.</p>
      </c:if>
      <c:if test="${not empty error}">
        <p class="alert error" role="alert"><c:out value="${error}"/></p>
      </c:if>

      <fieldset class="tabs">
        <legend class="sr-only">Account type</legend>
        <label><input type="radio" name="role" value="student" ${param.role != 'admin' ? 'checked' : ''}><span>Student</span></label>
        <label><input type="radio" name="role" value="admin" ${param.role == 'admin' ? 'checked' : ''}><span>Administrator</span></label>
      </fieldset>

      <%-- The ID comes back after a failed attempt (${param}) or from the
           "Remember me" cookie (${cookie}). --%>
      <c:set var="remembered" value="${cookie.rememberUser.value}"/>
      <label for="username">Student / Staff ID</label>
      <input type="text" id="username" name="username" required autocomplete="username"
             placeholder="e.g. 202301010101" maxlength="20"
             value="<c:out value='${not empty param.username ? param.username : remembered}'/>">

      <label for="password">Password</label>
      <input type="password" id="password" name="password" required minlength="6" autocomplete="current-password">

      <label class="check">
        <input type="checkbox" name="remember" ${not empty remembered ? 'checked' : ''}> Remember my ID for 7 days
      </label>
      <button class="btn block" type="submit">Log in</button>
      <p class="hint">No account yet? <a href="${ctx}/register">Register here</a>.</p>
      <details class="demo">
        <summary>Demo accounts</summary>
        <p>Student: <code>202301010101</code> / <code>student123</code><br>
           Administrator: <code>admin</code> / <code>admin123</code></p>
      </details>
    </form>
  </div>
</div>

<jsp:include page="common/footer.jsp"/>
