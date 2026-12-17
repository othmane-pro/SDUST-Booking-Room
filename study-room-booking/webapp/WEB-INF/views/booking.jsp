<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="${room.name}"/>
  <jsp:param name="active" value="book"/>
</jsp:include>

<div class="page-banner booking">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb">
      <a href="${ctx}/home">Home</a> &gt; <a href="${ctx}/rooms">Browse Rooms</a> &gt; <c:out value="${room.name}"/>
    </nav>
    <h1><c:out value="${room.name}"/></h1>
  </div>
</div>

<section>
  <div class="wrap two">
    <article class="info">
      <%-- Photo gallery: click to open the jQuery lightbox. --%>
      <div class="gallery lightbox-group">
        <img class="g1" src="${ctx}/images/${room.image}" alt="${room.name}">
        <img class="g2" src="${ctx}/images/student-library.jpg" alt="Library reading area">
        <img class="g3" src="${ctx}/images/library-building.jpg" alt="Library building">
      </div>
      <h2><c:out value="${room.name}"/> <span class="tag">${room.typeLabel}</span></h2>
      <p class="meta">📍 <c:out value="${room.location}"/> · 👥 up to ${room.capacity}${room.capacity == 1 ? ' person' : ' people'} · ${room.area} m²</p>
      <h3>About this room</h3>
      <p><c:out value="${room.description}"/></p>
      <h3>Facilities</h3>
      <ul class="amen">
        <c:forEach var="f" items="${room.facilities}"><li><c:out value="${f}"/></li></c:forEach>
      </ul>

      <h3>Availability on <span id="slot-date"><c:out value="${empty param.date ? today : param.date}"/></span></h3>
      <%-- Filled by jQuery AJAX from /api/availability (JSON). --%>
      <div class="slots" id="slots" aria-live="polite" data-room="${room.id}">
        <span class="loading">Loading…</span>
      </div>
      <ul class="legend">
        <li><i class="lg free"></i>Free (click to choose)</li>
        <li><i class="lg taken"></i>Booked</li>
        <li><i class="lg cart"></i>In your cart</li>
        <li><i class="lg past"></i>Past</li>
      </ul>

      <h3>Opening hours and price</h3>
      <table class="data">
        <thead><tr><th scope="col">Day</th><th scope="col">Hours</th><th scope="col">Price</th></tr></thead>
        <tbody>
          <tr><td>Monday - Friday</td><td>08:00 - 22:00</td><td>¥${room.price} / hour</td></tr>
          <tr><td>Saturday - Sunday</td><td>09:00 - 20:00</td><td>¥${room.price} / hour</td></tr>
        </tbody>
      </table>
    </article>

    <c:choose>
      <c:when test="${not empty sessionScope.user}">
        <%-- POST: this form changes data on the server. novalidate is NOT set, so the
             HTML5 checks run first; js/booking.js adds the rule checks and the live check. --%>
        <form class="panel form" id="booking-form" action="${ctx}/bookings" method="post"
              data-price="${room.price}" data-capacity="${room.capacity}">
          <h2 class="h3">Book this room</h2>
          <p class="price">¥${room.price} <span>/ hour</span></p>
          <c:if test="${not empty error}">
            <p class="alert error" role="alert"><c:out value="${error}"/></p>
          </c:if>
          <input type="hidden" name="roomId" value="${room.id}">

          <label for="date">Date</label>
          <input type="date" id="date" name="date" required min="${today}" max="${maxDate}"
                 value="<c:out value='${empty param.date ? today : param.date}'/>">

          <div class="row">
            <div>
              <label for="start">Start time</label>
              <input type="time" id="start" name="start" required step="3600" min="08:00" max="21:00"
                     value="<c:out value='${param.start}'/>">
            </div>
            <div>
              <label for="hours">Duration</label>
              <select id="hours" name="hours">
                <c:forEach var="h" begin="1" end="${maxHours}">
                  <option value="${h}" ${param.hours == h ? 'selected' : ''}>${h} hour${h > 1 ? 's' : ''}</option>
                </c:forEach>
              </select>
            </div>
          </div>

          <label for="people">Number of people</label>
          <input type="number" id="people" name="people" min="1" max="${room.capacity}" required
                 value="<c:out value='${empty param.people ? 1 : param.people}'/>">

          <label for="purpose">Purpose</label>
          <select id="purpose" name="purpose">
            <c:forEach var="p" items="${['Self study', 'Group discussion', 'Project meeting', 'Presentation practice']}">
              <option ${param.purpose == p ? 'selected' : ''}>${p}</option>
            </c:forEach>
          </select>

          <label for="note">Note (optional)</label>
          <textarea id="note" name="note" rows="2" maxlength="200" placeholder="e.g. need HDMI cable"><c:out value="${param.note}"/></textarea>

          <%-- Live check result (JavaScript + AJAX). --%>
          <p id="live-check" class="live-check" aria-live="polite">Choose a date and a start time.</p>

          <div class="summary">
            <div><span id="sum-line">¥${room.price} × 1 hour</span><span id="sum-sub">¥${room.price}</span></div>
            <div class="total"><span>Total</span><span id="sum-total">¥${room.price}</span></div>
          </div>
          <label class="check"><input type="checkbox" name="agree" required> I agree to the booking rules</label>
          <div class="btn-row">
            <button class="btn line" type="submit" name="action" value="add">Add to cart</button>
            <button class="btn gold" type="submit" name="action" value="book">Book now</button>
          </div>
        </form>
      </c:when>
      <c:otherwise>
        <aside class="panel">
          <h2 class="h3">Book this room</h2>
          <p class="price">¥${room.price} <span>/ hour</span></p>
          <p>Please log in to book this room. You can still check the free hours on the left.</p>
          <c:url var="loginUrl" value="/login"><c:param name="next" value="${ctx}/room?id=${room.id}"/></c:url>
          <a class="btn block" href="${loginUrl}">Log in to book</a>
          <a class="btn block line" href="${ctx}/register">Create an account</a>
        </aside>
      </c:otherwise>
    </c:choose>
  </div>
</section>

<jsp:include page="common/footer.jsp">
  <jsp:param name="script" value="booking.js"/>
</jsp:include>
