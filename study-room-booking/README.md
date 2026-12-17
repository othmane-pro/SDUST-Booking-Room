# SDUST Study Room Booking — Java Web Application

Web Application course final project. Students register, log in, browse and filter study rooms,
check the free hours live, collect time slots in a session cart, confirm or cancel bookings.
Administrators add and edit rooms on a dashboard.

Runs on **Apache Tomcat 10.1** (Jakarta EE 10, Servlet 6.0, JSP 3.1, JSTL 3.0). No database:
data is kept in CSV files (see [Where the data is saved](#where-the-data-is-saved)).

> **Use the Tomcat URL: <http://localhost:8080/study-room-booking/>.**
> The `.html` files in the project's top folder are the original static prototype. Opened directly
> or with VS Code *Live Server* (port 5501) they only show the layout, so log in, register and
> booking cannot work there.

## Requirements

| Tool | Version used | Notes |
|------|--------------|-------|
| JDK | 17 or newer (tested with OpenJDK 27) | `javac` and `jar` must be on the PATH |
| Apache Tomcat | 10.1.x | Downloaded to `../tools/tomcat` for this project |
| JSTL | jakarta.servlet.jsp.jstl-api 3.0.0 + org.glassfish.web jakarta.servlet.jsp.jstl 3.0.1 | Already in `webapp/WEB-INF/lib` |
| jQuery | 4.1.0 | Already in `webapp/js` (no internet needed) |

## Build and run

### Option A – terminal (macOS / Linux)

```sh
cd study-room-booking
./build.sh deploy                 # compile, build dist/study-room-booking.war, copy it to Tomcat
../tools/tomcat/bin/startup.sh    # start Tomcat (stop with shutdown.sh)
```

Open <http://localhost:8080/study-room-booking/>.

To use another Tomcat: `CATALINA_HOME=/path/to/apache-tomcat-10.1.x ./build.sh deploy`.

### Option B – by hand (any OS, e.g. Windows)

```sh
cd study-room-booking
mkdir webapp\WEB-INF\classes
javac --release 17 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d webapp\WEB-INF\classes  (all .java files under src)
cd webapp && jar -cf ..\dist\study-room-booking.war . && cd ..
copy dist\study-room-booking.war "%CATALINA_HOME%\webapps\"
"%CATALINA_HOME%\bin\startup.bat"
```

You can also skip the WAR and copy the whole `webapp` folder to `%CATALINA_HOME%\webapps\study-room-booking`
(an "exploded" deployment).

### Option C – VS Code

Open the **WebApp-Final_Project** folder (not a subfolder). `.vscode/settings.json` tells the Red Hat
*Language Support for Java* extension where the sources are (`study-room-booking/src`) and which jars
to compile against (Tomcat's `servlet-api.jar`, `jsp-api.jar`, `el-api.jar` and the two JSTL jars), so
the editor shows **0 Problems**. Keep only one Java extension active: if Oracle's "Java" extension is
installed too, disable it for this workspace, because it does not read these settings. After changing
the settings, run *Java: Clean Java Language Server Workspace* once.

`.vscode/tasks.json` has three tasks (Terminal ▸ Run Task): **Build WAR**, **Build and deploy to Tomcat**
and **Start Tomcat**. With the *Community Server Connectors* extension you can also add the
`tools/tomcat` folder as a server and right-click `dist/study-room-booking.war` ▸ *Run on Server*.

### Demo accounts

| Role | ID | Password |
|------|----|----------|
| Student | `202301010101` | `student123` |
| Student | `202301010102` | `student123` |
| Administrator | `admin` | `admin123` |

Demo bookings around today's date are created the first time the app starts (when `bookings.csv`
does not exist yet).

### Where the data is saved

The CSV files are saved **outside** the deployed application, in the folder set by the `dataDir`
context parameter in `web.xml` (default `${catalina.base}/srb-data`, here `tools/tomcat/srb-data`).
Tomcat deletes the unpacked application folder whenever a new WAR is deployed, so data saved inside
it would be lost. On the first start the folder gets `users.csv` and `rooms.csv` from
`webapp/WEB-INF/data`. Accounts, rooms and bookings then survive restarts and redeploys. To start
again from the demo data, stop Tomcat and delete the `srb-data` folder. The folder in use is written
to Tomcat's `localhost.<date>.log` at startup.

## Project layout

```
study-room-booking/
├── build.sh                        build + deploy script
├── src/edu/sdust/srb/
│   ├── model/    User, Room, Booking            JavaBeans
│   ├── dao/      UserDao, RoomDao, BookingDao   CSV file access (+ CsvFile, DataStore)
│   ├── servlet/  Login, Logout, Register, Home, Room, Booking, Availability, Admin, Debug, Theme
│   ├── filter/   AuthFilter                     login / admin protection
│   └── util/     BookingRules, CsvUtil, PasswordUtil
└── webapp/                         = the WAR content
    ├── index.jsp                   welcome file -> forwards to /home
    ├── css/style.css
    ├── js/app.js, booking.js, effects.js, jquery-4.1.0.min.js
    ├── images/
    └── WEB-INF/
        ├── web.xml                 filter, session timeout, error pages, encoding, no-scriptlet rule
        ├── lib/                    JSTL jars
        ├── data/                   starting users.csv and rooms.csv (copied to dataDir on first start)
        └── views/                  JSP pages (only reachable through servlets = MVC)
            └── common/             header.jsp, footer.jsp, room-card.jspf
```

## URLs

| URL | Method | Servlet | Login |
|-----|--------|---------|-------|
| `/` → `/home` | GET | HomeServlet | – |
| `/rooms?building=&type=&f=&people=&price=&sort=` | GET | RoomServlet | – |
| `/room?id=A102` | GET | RoomServlet | – |
| `/api/availability?roomId=&date=[&start=&hours=&people=]` | GET (JSON) | AvailabilityServlet | – |
| `/login` | GET, POST | LoginServlet | – |
| `/register` | GET, POST | RegisterServlet | – |
| `/logout` | POST only | LogoutServlet | – |
| `/bookings` | GET, POST (add, book, remove, checkout, cancel) | BookingServlet | student |
| `/admin` | GET, POST | AdminServlet | admin |
| `/debug` | GET, POST | DebugServlet | – |
| `/theme` | POST | ThemeServlet | – |

## Where each technology is used

| # | Technology | What it does here | Files |
|---|-----------|-------------------|-------|
| 1 | **HTML5** | Semantic `header/nav/main/section/article/aside/footer/figure/details/address`; form types `date, time, number, email, search`; validation attributes `required, min, max, step, pattern, minlength, maxlength`; `datalist`, `meter`, `fieldset/legend`, ARIA labels | `WEB-INF/views/*.jsp`, `common/header.jsp`, `common/footer.jsp` |
| 2 | **CSS** | Flexbox: navbar (`.mainnav .wrap`, `.nav-links`, `.nav-user`), cards (`.card`, `.card .body`, `.foot`), forms (`.form`, `.btn-row`, `.flash`). Grid: rooms gallery (`.grid`, `.photo-grid`, `.gallery`), availability slots (`.slots`), dashboards (`.dashboard` with `grid-template-areas`, `.summary-cards`, `.debug-grid`). Media queries at 1000 / 900 / 600 px + print; dark theme with CSS variables | `webapp/css/style.css` |
| 3 | **JavaScript** | DOM selection and events, mobile menu, register form validation (Constraint Validation API, `setCustomValidity`, password meter), confirm before cancel, history table filter, live booking-time check (end time, price, opening hours, past time, group size) | `js/app.js`, `js/booking.js` (part A) |
| 4 | **jQuery** | AJAX `$.getJSON` / `$.ajax` to AvailabilityServlet for the hour grid and the slot check; AJAX status-code demo; effects `fadeIn/fadeOut/slideUp/slideDown/delay`; photo lightbox with keyboard keys | `js/booking.js` (part B), `js/effects.js` |
| 5 | **HTTP** | GET for reading (search/filter forms, JSON API), POST for changes (login, logout, booking, admin, theme); status codes 200, 302, 400, 401, 403, 404, 405, 409, 500; redirect (`sendRedirect`, Post/Redirect/Get) vs forward (`RequestDispatcher.forward`); `Cache-Control` header; request headers shown on the debug page | `servlet/BaseServlet.java`, all servlets, `filter/AuthFilter.java`, `views/debug.jsp`, `views/error.jsp` |
| 6 | **Servlets & Filter** | `@WebServlet` annotations for all servlets; AuthFilter, error pages, encoding and welcome file configured in `web.xml` (with an `init-param`); AvailabilityServlet writes JSON | `src/edu/sdust/srb/servlet/*`, `filter/AuthFilter.java`, `WEB-INF/web.xml` |
| 7 | **Cookies** | `rememberUser` (7 days, HttpOnly) fills in the login ID; `lastRoom` (30 days) powers "Continue booking" and the *Book a Room* link; `theme` (1 year) switches dark/light mode; all read in JSP with `${cookie.x.value}` | `LoginServlet.java`, `RoomServlet.java`, `ThemeServlet.java`, `HomeServlet.java`, `header.jsp`, `login.jsp`, `home.jsp`, `debug.jsp` |
| 8 | **Sessions** | `HttpSession` holds the `user`, the booking `cart` (List&lt;Booking&gt;), the `next` page and one-time `flash` messages; 30-minute timeout + cookie-only tracking in `web.xml`; new session after login (fixation protection); `invalidate()` on logout | `LoginServlet.java`, `LogoutServlet.java`, `BookingServlet.java`, `AuthFilter.java`, `web.xml`, `debug.jsp` |
| 9 | **JSP** | Every page is a JSP under `WEB-INF/views`; shared header/footer with `<jsp:include>` + `<jsp:param>`; room card with the static `<%@ include %>` directive; `<jsp:forward>` in `index.jsp`; `<jsp:useBean>` in the footer; `isErrorPage` error page | `webapp/index.jsp`, `WEB-INF/views/**` |
| 10 | **EL & JSTL** | No scriptlets (`<scripting-invalid>true` in web.xml makes them a compile error). EL: `${param}`, `${paramValues}`, `${cookie}`, `${sessionScope}`, `${requestScope}`, `${pageContext}`, map access `${roomsById[b.roomId]}`, ternary, `empty`. JSTL core: `c:forEach` (with `varStatus`, `begin/end`), `c:if`, `c:choose/when/otherwise`, `c:set`, `c:remove`, `c:out`, `c:url/c:param`. JSTL fmt: `fmt:formatDate`, `fmt:formatNumber`, `fmt:setLocale` | all JSPs; dates in `my-bookings.jsp`, `admin.jsp`, `debug.jsp`, `footer.jsp` |
| – | **JavaBeans & DAO** | `User`, `Room`, `Booking` beans (private fields, no-arg constructor, getters/setters, derived getters for EL); DAOs read/write the CSV files in the `dataDir` folder | `model/*`, `dao/*` |

## Booking rules (checked in the browser and again on the server)

* Opening hours 08:00–22:00 on weekdays, 09:00–20:00 at weekends; bookings start on the hour.
* 1 to 3 hours per booking, at most 7 days ahead, not in the past.
* Group size must fit the room's capacity.
* No overlap with confirmed bookings of the room, with the user's own bookings that day, or with items in the cart.
* Checkout checks every cart item again, in case someone booked the slot in the meantime.
