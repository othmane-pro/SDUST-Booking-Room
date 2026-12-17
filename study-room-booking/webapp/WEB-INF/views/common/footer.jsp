<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Shared footer. ${param.script} names an extra page script, e.g. booking.js --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:useBean id="footerNow" class="java.util.Date"/>
</main>
<footer>
  <div class="wrap fcols">
    <div>
      <div class="fbrand">
        <img src="${ctx}/images/sdust-emblem.png" alt="" width="52" height="52"><b>SDUST Study Room Booking</b>
      </div>
      <p>An online system for students to find and reserve study rooms across campus, by the hour.</p>
    </div>
    <div>
      <h2 class="fh">Services</h2>
      <ul>
        <li><a href="${ctx}/rooms">Browse rooms</a></li>
        <li><a href="${ctx}/bookings">My bookings</a></li>
        <li><a href="${ctx}/register">Create an account</a></li>
      </ul>
    </div>
    <div>
      <h2 class="fh">Help</h2>
      <ul>
        <li><a href="${ctx}/home#faq">Booking rules</a></li>
        <li><a href="${ctx}/debug">About / Debug</a></li>
        <li><a href="${ctx}/login">Admin login</a></li>
      </ul>
    </div>
    <div>
      <h2 class="fh">Contact</h2>
      <address>
        <ul>
          <li>Study Space Service Desk, Library 1F</li>
          <li>Open daily 08:00 - 22:00</li>
          <li>Qingdao, Shandong, China</li>
        </ul>
      </address>
    </div>
  </div>
  <div class="copy">
    © <fmt:formatDate value="${footerNow}" pattern="yyyy"/> SDUST Study Room Booking · Web Application Course Final Project
  </div>
</footer>

<script src="${ctx}/js/jquery-4.1.0.min.js"></script>
<script src="${ctx}/js/app.js"></script>
<script src="${ctx}/js/effects.js"></script>
<c:if test="${not empty param.script}">
  <script src="${ctx}/js/${param.script}"></script>
</c:if>
</body>
</html>
