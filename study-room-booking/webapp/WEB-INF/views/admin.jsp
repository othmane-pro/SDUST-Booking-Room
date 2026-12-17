<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="en_GB"/>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Admin"/>
  <jsp:param name="active" value="admin"/>
</jsp:include>

<div class="page-banner rooms">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb"><a href="${ctx}/home">Home</a> &gt; Administration</nav>
    <h1>Administration dashboard</h1>
  </div>
</div>

<section>
  <div class="wrap">
    <%-- Dashboard: CSS Grid with named areas (see .dashboard in style.css). --%>
    <div class="dashboard">
      <div class="kpi k1"><span>Rooms</span><b>${rooms.size()}</b></div>
      <div class="kpi k2"><span>Users</span><b>${userCount}</b></div>
      <div class="kpi k3"><span>Bookings today</span><b>${todayCount}</b></div>
      <div class="kpi k4"><span>Active bookings</span><b>${activeCount}</b></div>
      <div class="kpi k5"><span>Booked value</span><b><fmt:formatNumber value="${revenue}" type="currency" currencySymbol="¥" maxFractionDigits="0"/></b></div>

      <div class="panel-box rooms-box">
        <div class="sec-title"><h2><small>Rooms</small>All rooms</h2>
          <a class="btn small" href="${ctx}/admin#room-form" id="new-room">+ New room</a></div>
        <div class="table-scroll">
          <table class="data">
            <thead><tr><th scope="col">ID</th><th scope="col">Name</th><th scope="col">Type</th><th scope="col">Location</th>
              <th scope="col">Cap.</th><th scope="col">¥/h</th><th scope="col">Status</th><th scope="col"></th></tr></thead>
            <tbody>
              <c:forEach var="r" items="${rooms}">
                <tr class="${form.id == r.id ? 'editing' : ''}">
                  <td>${r.id}</td>
                  <td><c:out value="${r.name}"/></td>
                  <td>${r.typeLabel}</td>
                  <td><c:out value="${r.location}"/></td>
                  <td>${r.capacity}</td>
                  <td>${r.price}</td>
                  <td>${r.active ? '<span class="pill ok">Open</span>' : '<span class="pill cancel">Closed</span>'}</td>
                  <td><a class="btn small line" href="${ctx}/admin?edit=${r.id}#room-form">Edit</a></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </div>

      <div class="panel-box recent-box">
        <h2 class="h3">Latest bookings</h2>
        <ul class="recent">
          <c:forEach var="b" items="${recent}">
            <li>
              <b>${b.roomId}</b> · <fmt:formatDate value="${b.dateValue}" pattern="d MMM"/>, ${b.timeRange}
              <span class="who"><c:out value="${b.username}"/></span>
              <c:if test="${b.status == 'CANCELLED'}"><span class="pill cancel">Cancelled</span></c:if>
            </li>
          </c:forEach>
        </ul>
      </div>

      <%-- Add / edit form. Same form for both: mode=new or mode=edit. --%>
      <c:set var="isNewRoom" value="${empty form or (not empty isNew and isNew)}"/>
      <form class="panel-box form room-form" id="room-form" action="${ctx}/admin" method="post">
        <h2 class="h3">${isNewRoom ? 'Add a new room' : 'Edit room '.concat(form.id)}</h2>
        <c:if test="${not empty errors}">
          <div class="alert error" role="alert"><ul>
            <c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach>
          </ul></div>
        </c:if>
        <input type="hidden" name="mode" value="${isNewRoom ? 'new' : 'edit'}">
        <div class="row">
          <div>
            <label for="a-id">Room ID</label>
            <input id="a-id" name="id" required pattern="[A-Za-z]\d{3}" maxlength="4" title="One letter and 3 digits, e.g. C210"
                   value="<c:out value='${form.id}'/>" ${isNewRoom ? '' : 'readonly'}>
          </div>
          <div>
            <label for="a-type">Type</label>
            <select id="a-type" name="type" required>
              <c:forEach var="t" items="${['booth', 'group', 'seminar']}">
                <option value="${t}" ${form.type == t ? 'selected' : ''}>${t}</option>
              </c:forEach>
            </select>
          </div>
        </div>
        <label for="a-name">Name</label>
        <input id="a-name" name="name" required minlength="3" maxlength="60" value="<c:out value='${form.name}'/>">
        <div class="row">
          <div>
            <label for="a-building">Building</label>
            <input id="a-building" name="building" required list="building-list" value="<c:out value='${form.building}'/>">
            <datalist id="building-list">
              <c:forEach var="b" items="${buildings}"><option value="${b}"></option></c:forEach>
            </datalist>
          </div>
          <div>
            <label for="a-floor">Floor</label>
            <input id="a-floor" name="floor" type="number" min="1" max="20" required value="${empty form ? 1 : form.floor}">
          </div>
        </div>
        <div class="row three">
          <div><label for="a-cap">Capacity</label>
            <input id="a-cap" name="capacity" type="number" min="1" max="50" required value="${empty form ? 4 : form.capacity}"></div>
          <div><label for="a-area">Area (m²)</label>
            <input id="a-area" name="area" type="number" min="2" max="500" required value="${empty form ? 12 : form.area}"></div>
          <div><label for="a-price">¥ / hour</label>
            <input id="a-price" name="price" type="number" min="0" max="500" required value="${empty form ? 20 : form.price}"></div>
        </div>
        <label for="a-fac">Facilities (separate with ;)</label>
        <input id="a-fac" name="facilities" placeholder="Wi-Fi; Whiteboard; Projector" value="<c:out value='${form.facilitiesText}'/>">
        <label for="a-desc">Description</label>
        <textarea id="a-desc" name="description" rows="3" maxlength="300"><c:out value="${form.description}"/></textarea>
        <label for="a-image">Photo</label>
        <select id="a-image" name="image">
          <c:forEach var="img" items="${images}">
            <option ${form.image == img ? 'selected' : ''}>${img}</option>
          </c:forEach>
        </select>
        <img id="image-preview" class="preview" src="${ctx}/images/${empty form ? images[0] : form.image}" alt="Selected photo">
        <label class="check"><input type="checkbox" name="active" ${empty form or form.active ? 'checked' : ''}> Open for booking</label>
        <div class="btn-row">
          <button class="btn" type="submit">${isNewRoom ? 'Add room' : 'Save changes'}</button>
          <a class="btn line" href="${ctx}/admin">Clear form</a>
        </div>
      </form>
    </div>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
