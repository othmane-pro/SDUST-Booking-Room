<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Shared page header. Included by every view with
     <jsp:include page="common/header.jsp"><jsp:param name="title" .../><jsp:param name="active" .../></jsp:include>
     Reads the page title and active menu item from ${param}, the user from the session,
     and the theme from a cookie. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<c:set var="here" value="${requestScope['jakarta.servlet.forward.request_uri']}${empty requestScope['jakarta.servlet.forward.query_string'] ? '' : '?'}${requestScope['jakarta.servlet.forward.query_string']}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Book study rooms in the library and teaching buildings of SDUST.">
  <title><c:out value="${param.title}"/> - SDUST Study Room Booking</title>
  <link rel="icon" href="${ctx}/images/sdust-emblem.png">
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="${cookie.theme.value == 'dark' ? 'dark' : 'light'}" data-ctx="${ctx}">
<a class="skip" href="#main">Skip to content</a>

<header>
  <div class="topbar">
    <div class="wrap">
      <span>Shandong University of Science and Technology · Library &amp; Study Space Services</span>
      <span class="links">
        <a href="${ctx}/home#faq">Help</a>
        <a href="${ctx}/debug">About / Debug</a>
        <%-- Theme switch: POST, because it changes something (a cookie). --%>
        <form class="inline" action="${ctx}/theme" method="post">
          <input type="hidden" name="mode" value="${cookie.theme.value == 'dark' ? 'light' : 'dark'}">
          <input type="hidden" name="back" value="<c:out value='${here}'/>">
          <button type="submit" class="linkbtn" title="Change colour theme">
            ${cookie.theme.value == 'dark' ? '☀ Light mode' : '☾ Dark mode'}
          </button>
        </form>
      </span>
    </div>
  </div>

  <div class="brand">
    <div class="wrap">
      <a class="brand-left" href="${ctx}/home">
        <img src="${ctx}/images/sdust-emblem.png" alt="SDUST emblem" width="58" height="58">
        <div>
          <div class="brand-title">山东科技大学 自习室预约</div>
          <div class="brand-sub">SDUST Study Room Booking System</div>
        </div>
      </a>
      <form class="brand-right" action="${ctx}/rooms" method="get" role="search">
        <input type="search" name="q" placeholder="Search rooms, e.g. A102" aria-label="Search rooms"
               value="<c:out value='${param.q}'/>">
        <button class="btn small" type="submit">Search</button>
      </form>
    </div>
  </div>

  <nav class="mainnav" aria-label="Main menu">
    <div class="wrap">
      <button type="button" class="nav-toggle" aria-expanded="false" aria-controls="nav-links">☰ Menu</button>
      <div class="nav-links" id="nav-links">
        <a href="${ctx}/home" class="${param.active == 'home' ? 'active' : ''}">Home</a>
        <a href="${ctx}/rooms" class="${param.active == 'rooms' ? 'active' : ''}">Browse Rooms</a>
        <c:choose>
          <c:when test="${not empty cookie.lastRoom}">
            <c:url var="bookUrl" value="/room"><c:param name="id" value="${cookie.lastRoom.value}"/></c:url>
            <a href="${bookUrl}" class="${param.active == 'book' ? 'active' : ''}">Book a Room</a>
          </c:when>
          <c:otherwise>
            <a href="${ctx}/rooms" class="${param.active == 'book' ? 'active' : ''}">Book a Room</a>
          </c:otherwise>
        </c:choose>
        <a href="${ctx}/bookings" class="${param.active == 'mine' ? 'active' : ''}">My Bookings
          <c:if test="${not empty sessionScope.cart}"><span class="badge">${sessionScope.cart.size()}</span></c:if>
        </a>
        <c:if test="${sessionScope.user.admin}">
          <a href="${ctx}/admin" class="${param.active == 'admin' ? 'active' : ''}">Admin</a>
        </c:if>
        <a href="${ctx}/debug" class="${param.active == 'debug' ? 'active' : ''}">About / Debug</a>
      </div>
      <div class="nav-user">
        <c:choose>
          <c:when test="${not empty sessionScope.user}">
            <span class="avatar" title="${sessionScope.user.username}">${sessionScope.user.initial}</span>
            <span class="uname"><c:out value="${sessionScope.user.fullName}"/></span>
            <form class="inline" action="${ctx}/logout" method="post">
              <button type="submit" class="btn small line">Log out</button>
            </form>
          </c:when>
          <c:otherwise>
            <a href="${ctx}/login" class="${param.active == 'login' ? 'active' : ''}">Log in</a>
            <a href="${ctx}/register" class="${param.active == 'register' ? 'active' : ''}">Register</a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </nav>
</header>

<%-- One-time message from the servlet (Post/Redirect/Get), removed after it is shown. --%>
<c:if test="${not empty sessionScope.flash}">
  <div class="wrap">
    <p class="flash ${sessionScope.flash[0]}" role="status"><c:out value="${sessionScope.flash[1]}"/>
      <button type="button" class="flash-close" aria-label="Close">×</button></p>
  </div>
  <c:remove var="flash" scope="session"/>
</c:if>
<main id="main">
