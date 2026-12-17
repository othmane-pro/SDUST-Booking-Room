<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="Home"/>
  <jsp:param name="active" value="home"/>
</jsp:include>

<section class="hero" aria-labelledby="hero-title">
  <div class="wrap">
    <p class="eyebrow">Shandong University of Science and Technology</p>
    <h1 id="hero-title">Reserve your study space on campus</h1>
    <p>Find a quiet booth, a group discussion room or a seminar room. Check availability in real time and book by the hour.</p>
    <%-- GET form: a search only reads data, and the result URL can be bookmarked. --%>
    <form class="searchbox" action="${ctx}/rooms" method="get">
      <div>
        <label for="s-building">Building</label>
        <select id="s-building" name="building">
          <option value="">All buildings</option>
          <c:forEach var="b" items="${buildings}"><option><c:out value="${b}"/></option></c:forEach>
        </select>
      </div>
      <div>
        <label for="s-type">Room type</label>
        <select id="s-type" name="type">
          <option value="">Any type</option>
          <option value="booth">Quiet booth</option>
          <option value="group">Group room</option>
          <option value="seminar">Seminar room</option>
        </select>
      </div>
      <div>
        <label for="s-people">People</label>
        <input type="number" id="s-people" name="people" min="1" max="50" placeholder="e.g. 4">
      </div>
      <div>
        <label for="s-price">Max ¥ / hour</label>
        <input type="number" id="s-price" name="price" min="0" step="1" placeholder="Any">
      </div>
      <button class="btn gold" type="submit">Search rooms</button>
    </form>
  </div>
</section>

<section class="stats" aria-label="Key numbers">
  <div class="wrap">
    <div><b>${roomCount}</b><span>Study rooms</span></div>
    <div><b>${buildingCount}</b><span>Buildings</span></div>
    <div><b>${monthBookings}</b><span>Bookings this month</span></div>
    <div><b>08-22</b><span>Opening hours daily</span></div>
  </div>
</section>

<%-- "Continue where you left off": the lastRoom cookie, set by RoomServlet. --%>
<c:if test="${not empty lastRoomObj}">
  <section class="resume" aria-label="Last visited room">
    <div class="wrap resume-box">
      <span>👋 Welcome back! Last time you looked at <b><c:out value="${lastRoomObj.name}"/></b>
        (<c:out value="${lastRoomObj.location}"/>).</span>
      <a class="btn small gold" href="${ctx}/room?id=${lastRoomObj.id}">Continue booking</a>
    </div>
  </section>
</c:if>

<section id="notices">
  <div class="wrap split">
    <section class="how-to-book" aria-labelledby="guide-title">
      <div class="sec-title">
        <h2 id="guide-title"><small>Guide</small>How to Book a Study Room</h2>
        <a href="${ctx}/rooms">View all rooms &gt;</a>
      </div>
      <ol class="steps">
        <li><span class="step-num">01</span><h3>Sign in</h3><p>Log in with your SDUST student ID, or create an account.</p></li>
        <li><span class="step-num">02</span><h3>Choose a room</h3><p>Filter rooms by building, type, size, facilities and price.</p></li>
        <li><span class="step-num">03</span><h3>Pick a time slot</h3><p>See the free hours live, add slots to your cart and confirm.</p></li>
        <li><span class="step-num">04</span><h3>Manage bookings</h3><p>View or cancel your reservations any time in My Bookings.</p></li>
      </ol>
    </section>
    <aside>
      <div class="side-box">
        <h2 class="h3">Opening hours</h2>
        <table>
          <tr><td>Mon - Fri</td><td>08:00 - 22:00</td></tr>
          <tr><td>Sat - Sun</td><td>09:00 - 20:00</td></tr>
          <tr><td>Holidays</td><td>Closed</td></tr>
        </table>
      </div>
      <div class="side-box">
        <h2 class="h3">Quick links</h2>
        <div class="quick">
          <a href="${ctx}/rooms">Browse rooms</a><a href="${ctx}/rooms?type=group">Group rooms</a>
          <a href="${ctx}/bookings">My bookings</a>
          <c:choose>
            <c:when test="${empty sessionScope.user}"><a href="${ctx}/login">Log in</a></c:when>
            <c:otherwise><a href="${ctx}/debug">My session</a></c:otherwise>
          </c:choose>
        </div>
      </div>
    </aside>
  </div>
</section>

<section class="grey" aria-labelledby="popular-title">
  <div class="wrap">
    <div class="sec-title">
      <h2 id="popular-title"><small>Popular</small>Most booked rooms</h2>
      <a href="${ctx}/rooms">View all rooms &gt;</a>
    </div>
    <div class="grid">
      <c:forEach var="r" items="${popular}">
        <%@ include file="common/room-card.jspf" %>
      </c:forEach>
    </div>
  </div>
</section>

<section aria-labelledby="about-title">
  <div class="wrap about">
    <img src="${ctx}/images/student-reading.jpg" alt="Student studying in the library" loading="lazy">
    <div>
      <h2 id="about-title">Study spaces across campus</h2>
      <p>The system brings together study rooms in the library and teaching buildings, so students can see what is free and book it in a few clicks.</p>
      <ul>
        <li>Quiet booths for individual study</li>
        <li>Group rooms with whiteboards and screens</li>
        <li>Seminar rooms for team projects and meetings</li>
      </ul>
      <a class="btn" href="${ctx}/rooms">Explore rooms</a>
    </div>
  </div>
</section>

<section aria-labelledby="gallery-title">
  <div class="wrap">
    <div class="sec-title">
      <h2 id="gallery-title"><small>Gallery</small>Campus and study spaces</h2>
      <span class="hint-small">Click a photo to enlarge it</span>
    </div>
    <%-- jQuery lightbox (js/effects.js) opens the big photo from data-full. --%>
    <div class="photo-grid lightbox-group">
      <figure><img src="${ctx}/images/campus-spring.jpg" alt="Campus road in spring" loading="lazy"><figcaption>Magnolia road in spring</figcaption></figure>
      <figure><img src="${ctx}/images/library-building.jpg" alt="Library building" loading="lazy"><figcaption>Library building</figcaption></figure>
      <figure><img src="${ctx}/images/student-library.jpg" alt="Reading area" loading="lazy"><figcaption>Reading area</figcaption></figure>
      <figure><img src="${ctx}/images/campus-gate.jpg" alt="Campus main gate" loading="lazy"><figcaption>Main gate</figcaption></figure>
    </div>
  </div>
</section>

<section class="faq" id="faq" aria-labelledby="faq-title">
  <div class="wrap">
    <div class="sec-title"><h2 id="faq-title"><small>Help</small>Frequently Asked Questions</h2></div>
    <div class="faq-list">
      <details open><summary>Who can book a study room?</summary><p>Any registered SDUST student can book a room after signing in with their student ID.</p></details>
      <details><summary>How far in advance can I book?</summary><p>You can book up to 7 days ahead. Each booking can last up to 3 hours and starts on the hour.</p></details>
      <details><summary>What is the booking cart?</summary><p>You can collect several time slots in your cart and confirm them together. The cart lives in your session, so it is emptied when you log out or after 30 minutes without activity.</p></details>
      <details><summary>Can I cancel my booking?</summary><p>Yes. Go to My Bookings and click Cancel any time before the booking starts.</p></details>
      <details><summary>What if I'm late?</summary><p>Your room is held for 15 minutes. After that, the booking is released so other students can use it.</p></details>
      <details><summary>Can I bring food or drinks?</summary><p>Water in a closed bottle is allowed. Food is not allowed in study rooms.</p></details>
    </div>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
