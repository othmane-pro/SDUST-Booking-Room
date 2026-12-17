<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Browse Rooms"/>
  <jsp:param name="active" value="rooms"/>
</jsp:include>

<div class="page-banner rooms">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb"><a href="${ctx}/home">Home</a> &gt; Browse Rooms</nav>
    <h1>Browse Rooms</h1>
  </div>
</div>

<section>
  <div class="wrap layout">
    <%-- Filter form uses GET: the chosen filters end up in the URL (?building=...&type=group). --%>
    <form class="filter form" action="${ctx}/rooms" method="get" id="filter-form">
      <h2 class="h3">Filter rooms</h2>
      <label for="f-q">Room or keyword</label>
      <input type="search" id="f-q" name="q" value="<c:out value='${param.q}'/>" placeholder="e.g. A102" maxlength="40">

      <label for="f-building">Building</label>
      <select id="f-building" name="building">
        <option value="">All buildings</option>
        <c:forEach var="b" items="${buildings}">
          <option ${param.building == b ? 'selected' : ''}><c:out value="${b}"/></option>
        </c:forEach>
      </select>

      <fieldset>
        <legend>Room type</legend>
        <label class="check"><input type="checkbox" name="type" value="booth" ${typeSel.contains('booth') ? 'checked' : ''}> Quiet booth</label>
        <label class="check"><input type="checkbox" name="type" value="group" ${typeSel.contains('group') ? 'checked' : ''}> Group room</label>
        <label class="check"><input type="checkbox" name="type" value="seminar" ${typeSel.contains('seminar') ? 'checked' : ''}> Seminar room</label>
      </fieldset>

      <fieldset>
        <legend>Facilities</legend>
        <c:forEach var="f" items="${['Projector', 'Whiteboard', 'Quiet zone', 'Video call', 'Wi-Fi']}">
          <label class="check"><input type="checkbox" name="f" value="${f}" ${facSel.contains(f) ? 'checked' : ''}> ${f}</label>
        </c:forEach>
      </fieldset>

      <label for="f-people">At least … people</label>
      <input type="number" id="f-people" name="people" min="1" max="50" value="<c:out value='${param.people}'/>">

      <label for="f-price">Max price per hour</label>
      <select id="f-price" name="price">
        <option value="">Any</option>
        <c:forEach var="p" items="${[15, 30, 60]}">
          <option value="${p}" ${param.price == p ? 'selected' : ''}>Under ¥${p}</option>
        </c:forEach>
      </select>
      <%-- The "Sort by" list below belongs to this form through form="filter-form". --%>
      <button class="btn block" type="submit">Apply filters</button>
      <a class="btn block line" href="${ctx}/rooms">Clear</a>
    </form>

    <div>
      <div class="toolbar">
        <span>Showing <b id="room-count">${rooms.size()}</b> ${rooms.size() == 1 ? 'room' : 'rooms'}</span>
        <label>Sort by
          <select id="sort" name="sort" form="filter-form">
            <option value="">Building</option>
            <option value="price" ${param.sort == 'price' ? 'selected' : ''}>Price: low to high</option>
            <option value="capacity" ${param.sort == 'capacity' ? 'selected' : ''}>Capacity: large first</option>
            <option value="name" ${param.sort == 'name' ? 'selected' : ''}>Name</option>
          </select>
        </label>
      </div>
      <c:choose>
        <c:when test="${empty rooms}">
          <div class="empty">
            <p>No rooms match these filters.</p>
            <a class="btn" href="${ctx}/rooms">Show all rooms</a>
          </div>
        </c:when>
        <c:otherwise>
          <div class="grid">
            <c:forEach var="r" items="${rooms}">
              <%@ include file="common/room-card.jspf" %>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
