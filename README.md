# SDUST Booking Room

A study room booking web application for **Shandong University of Science and Technology (SDUST)**, built as the
final project of the *Web Application* course. Students can register, log in, browse and filter study rooms,
check free hours live, collect time slots in a cart, and confirm or cancel their bookings. Administrators manage
rooms from a dashboard.

The project brings together the course topics: HTML5, CSS (Flexbox, Grid, media queries), JavaScript, jQuery and
AJAX, HTTP, Servlets and Filters, Cookies, Sessions, JSP, EL and JSTL, and JavaBeans with a DAO layer (MVC).

## Features

- **Home page** with campus photos, a lightbox gallery and a "Continue booking" shortcut (cookie based)
- **Rooms** list with filters by building, room type, facilities, group size and price, plus sorting
- **Booking** page with a live hour grid and slot check over AJAX (JSON API)
- **Login / Register** with client side validation and server side checks, "remember me" cookie
- **My Bookings** with a session cart, checkout, cancellation and a filterable history
- **Admin dashboard** to add and edit rooms
- Dark / light theme, responsive layout for mobile, custom 403 / 404 / 500 error pages

## Repository layout

| Path | What it is |
|------|------------|
| `index.html`, `rooms.html`, `booking.html`, `login.html`, `my-bookings.html`, `css/`, `images/` | The original static HTML/CSS prototype of the pages |
| `study-room-booking/` | The full Java web application (Servlets + JSP, runs on Tomcat 10.1) |
| `study-room-booking/src/edu/sdust/srb/` | Java sources: `model`, `dao`, `servlet`, `filter`, `util` |
| `study-room-booking/webapp/` | WAR content: JSP views, JS, CSS, images, `web.xml` |
| `study-room-booking/dist/` | Pre-built `study-room-booking.war` |
| `report/` | Final report (PDF), presentation slides, diagrams and screenshots |

## Tech stack

- **Front end:** HTML5, CSS3, JavaScript, jQuery 4.1 (bundled locally)
- **Back end:** Java 17+, Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0
- **Server:** Apache Tomcat 10.1
- **Storage:** CSV files (no database needed)

## Run it

You need JDK 17 or newer and Apache Tomcat 10.1.

```sh
cd study-room-booking
CATALINA_HOME=/path/to/apache-tomcat-10.1.x ./build.sh deploy   # compile, build the WAR, copy it to Tomcat
$CATALINA_HOME/bin/startup.sh
```

Then open <http://localhost:8080/study-room-booking/>.

Alternatively, copy `study-room-booking/dist/study-room-booking.war` into Tomcat's `webapps/` folder and start Tomcat.

The top level `.html` files are only the static prototype: opened directly they show the layout, but login and
booking only work through Tomcat. Full build options (Windows, VS Code), the URL map and a table of where each
course technology is used are in [`study-room-booking/README.md`](study-room-booking/README.md).

### Demo accounts

| Role | ID | Password |
|------|----|----------|
| Student | `202301010101` | `student123` |
| Administrator | `admin` | `admin123` |

## Booking rules

- Opening hours 08:00 to 22:00 on weekdays, 09:00 to 20:00 at weekends; bookings start on the hour
- 1 to 3 hours per booking, up to 7 days ahead, never in the past
- Group size must fit the room's capacity
- No overlap with other confirmed bookings, the user's own bookings that day, or items already in the cart

## Author

Othmane Lemrabet, Web Application course final project, SDUST.
