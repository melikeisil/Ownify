# Ownify
Ownify is a marketplace web application: users register, post listings with photos, browse and filter the shop, save items to a wishlist and message sellers directly. The backend is built with Spring Boot, while the frontend uses static HTML, CSS, and JavaScript files.

![Ownify shop](docs/screenshots/shop.jpg)

---

## Features

- **User Authentication:** Register, log in and log out; passwords are hashed with BCrypt.
- **Listings:** Post an ad with title, category, brand, location, price and photos (at least one photo is required).
- **Shop:** Filter by category, brand, location and price, and search from the header on any page.
- **Wishlist:** Save listings and remove them again.
- **Messaging:** One-to-one buyer–seller conversations, stored in the database ("Message Seller" on a listing).
- **Dashboard:** See and delete your own listings; update your name and phone number in Settings.
- **Seller phone:** Shown only to signed-in users.
- **Sample data:** 12 demo listings are added on first start so a fresh install has something to browse.
- **Static Pages:** About Us, FAQs and Customer Support.

---

## Project Structure

```
Ownify/
├── README.md
├── .gitignore
└── ownify/                      # Spring Boot application (Maven project)
    ├── src/
    │   ├── main/
    │   │   ├── java/com/ownify/
    │   │   │   ├── Controller/      # Controllers for web/API endpoints
    │   │   │   ├── Entity/          # JPA Entities
    │   │   │   ├── Model/           # Data models (e.g., for messaging)
    │   │   │   ├── Repository/      # Spring Data JPA repositories
    │   │   │   ├── Service/         # Business logic services
    │   │   │   └── config/          # Configuration classes (security, CORS, etc.)
    │   │   └── resources/
    │   │       ├── static/          # Static files (index.html, CSS, JS, images)
    │   │       └── application.properties # App configuration
    │   └── test/                    # Test files
    ├── uploads/                     # Photos uploaded with listings (created at runtime, not in git)
    └── pom.xml                      # Maven dependencies
```

---

## Getting Started

### Prerequisites
- **Java 17** or higher
- **Maven 3.6+** (the repository does not include the Maven wrapper)
- (Optional) An IDE such as IntelliJ IDEA, Eclipse, or VS Code

### Installation

1. **Clone the Repository**
```
   git clone https://github.com/melikeisil/Ownify.git
   cd Ownify/ownify
```
2. **Set environment variables** (see [Environment Variables](#environment-variables))
   ```
   export DB_PASSWORD='<choose-a-database-password>'
   export ADMIN_PASSWORD='<choose-an-admin-password>'
   ```
   On Windows (PowerShell): `$env:DB_PASSWORD='...'`. You can also keep them in a local
   `.env` file for your IDE/run configuration; `.env` is ignored by git and must never be committed.

3. **Build the Project**
   ```
   mvn clean install
   ```

4. **Run the Application**
   ```
   mvn spring-boot:run
   ```
   Or run `Application.java` from your IDE with the same environment variables.

5. **Access the Application**
   - Homepage: [http://localhost:8080/](http://localhost:8080/)
   - Login/Register: `/signin`, `/signup`
   - Dashboard: `/dashboard`
   - Post an ad: `/adPosting`
   - Messages: `/messaging`
   - Wishlist: `/wishlist`
   - Shop: `/shop`
   - About: `/about`
   - FAQs: `/faqs`
   - Customer Support: `/customer-support`

---

## Usage

- **Register** a new user or **log in** with existing credentials.
- **Post an ad** from the dashboard; add at least one photo (JPG, PNG, WEBP or GIF, up to 6).
- **Browse the shop**, filter it or search, and open a listing for details.
- **Add listings to your wishlist** for quick access.
- **Message the seller** from a listing; your conversations are under Messages (⋯ shows all of them).
- **Add your phone number** in Settings if you want signed-in buyers to be able to call you.

The 12 sample listings belong to an "Ownify Demo Store" account with a random password, so nobody can sign in as it. A message to the demo store gets one automatic reply.

> **Forgot password:** e-mail delivery is not set up yet, so password reset by e-mail is not available. Signed-in users can change their password in Settings.

## Screenshots

| Listing detail | Messages |
|---|---|
| ![Listing detail](docs/screenshots/product.jpg) | ![Messages](docs/screenshots/messages.jpg) |
| **Seller dashboard** | **Posting an ad** |
| ![Seller dashboard](docs/screenshots/dashboard.jpg) | ![Posting an ad](docs/screenshots/post.jpg) |

*Screens from the app running locally with test accounts and the seeded sample listings.*

---

## Technologies Used

- **Backend:** Spring Boot, Spring MVC, Spring Security, H2 Database
- **Frontend:** HTML, CSS, JavaScript (static files)
- **Build Tool:** Maven

---

## Configuration

- **Database:**
  - The application uses a **file-based** H2 database (`jdbc:h2:file:./ownifydb`), not an in-memory one.
    Data persists between restarts in `ownifydb.mv.db` in the working directory you start the app from
    (for example `ownify/` when using `mvn spring-boot:run`).
  - Database files (`*.mv.db`, `*.trace.db`) are local only and ignored by git.
  - If you already have a local `ownifydb.mv.db` created with a different password, either set
    `DB_PASSWORD` to that password or delete the file so a fresh database is created.
  - The H2 web console is **disabled by default**. For local debugging only, start with
    `H2_CONSOLE_ENABLED=true` (it is served at `/h2-console`).
  - You can change database settings in `ownify/src/main/resources/application.properties`.
- **Static Files:**
  - All static resources (HTML, CSS, JS) are located in `src/main/resources/static/`.
- **Uploaded photos:**
  - Saved to `uploads/` in the working directory and served at `/uploads/...`. The folder is ignored by git.
- **Port:**
  - The default port is `8080`. You can change it in `application.properties`.

---

## Environment Variables

No passwords are stored in `application.properties`; they are read from the environment.

| Variable             | Required | Default  | Description                                       |
|----------------------|----------|----------|---------------------------------------------------|
| `DB_USERNAME`        | No       | `sa`     | H2 datasource username                            |
| `DB_PASSWORD`        | Yes\*    | *(empty)* | H2 datasource password                            |
| `ADMIN_USERNAME`     | No       | `admin`  | Spring Security built-in user name                |
| `ADMIN_PASSWORD`     | Yes\*    | *(empty)* | Spring Security built-in user password; if unset, Spring Boot generates a random one at startup |
| `H2_CONSOLE_ENABLED` | No       | `false`  | Enables the H2 console at `/h2-console` (local debugging only) |

\* The application starts without them, but you should always set them outside of throwaway local runs.

---

## API Endpoints (Examples)

- `GET /api/products` — List all products
- `GET /api/categories` — List all categories
- `POST /api/upload-images` — Upload listing photos (multipart field `images`; requires login)
- `POST /api/products` — Add a new product (requires login and at least one uploaded photo)
- `GET /api/products/{id}` — Get product details
- `GET /api/products/mine` — Your own listings (requires login)
- `DELETE /api/products/{id}` — Delete a listing (owner only)
- `GET /api/products/{id}/seller-phone` — Seller's phone number (requires login)
- `GET /api/messages/conversations` — Your conversations (requires login)
- `GET /api/messages/with/{userId}` — Messages with one user (requires login)
- `POST /api/messages` — Send a message (JSON: `receiverId`, `content`; requires login)
- `POST /api/users` — User registration (JSON: `firstName`, `lastName`, `email`, `password`)
- `POST /api/login` — User login (JSON: `email`, `password`; starts a session)
- `GET /api/users/{id}` — Get your own user record (requires login; only your own `id`)
- `PUT /api/users/{id}` — Update your own user record (requires login; only your own `id`)
- `GET /api/users/check-email?email=...` — Check whether an email is already registered

Password hashes are never included in API responses.

> For more, see the controller classes in `ownify/src/main/java/com/ownify/Controller/`.

---

## Security Notes and Roadmap

> **Ownify is under active development.** This is not a final release and has not yet been hardened for production use.

**What is in place today**
- Passwords are hashed with BCrypt and are never returned in API responses.
- `GET/PUT /api/users/{id}` only allow access to your own record.
- The session id is rotated on login.
- Public product responses only include the seller's id and name, and never list who saved a product to their wishlist.
- Messages take the sender from the logged-in session; message responses contain only names, never e-mail addresses.
- Only the owner can delete a listing; the seller's phone number is shown only to signed-in users.
- Uploads accept only JPG, PNG, WEBP and GIF images and are stored under random file names.
- User-written text (titles, descriptions, messages) is escaped before it is shown on a page.
- Secrets are read from environment variables, and the H2 console is off by default.

**Known limitations**
- `SecurityConfig` currently ends with `anyRequest().permitAll()`. Access control is done manually in controllers by checking the `user` attribute in the HTTP session, and only where that check has been added.
- CSRF protection is disabled on most paths, including `/api/**`, `/dashboard/**`, `/wishlist/**`, `/messaging/**`, `/login` and the WebSocket endpoints.
- Session cookies are not marked secure (`server.servlet.session.cookie.secure=false`) so the app works over plain HTTP locally.
- Uploaded photos are public to anyone who has their URL.
- Password reset by e-mail is not implemented.

**Planned improvements**
- Proper Spring Security authentication and authorization rules
- CSRF protection
- HTTPS with secure cookies
- A production-ready database

---

## Contribution

Contributions are welcome! To contribute:
1. Fork the repository
2. Create a new branch (`git checkout -b feature/your-feature`)
3. Commit your changes (`git commit -am 'Add new feature'`)
4. Push to the branch (`git push origin feature/your-feature`)
5. Open a pull request

---

## License

No license has been chosen for this project yet, so all rights are reserved by the author.
If you want to allow reuse, add a `LICENSE` file (for example MIT or Apache-2.0) and update this section.

---

## Contact

For questions, suggestions, or support, please open an issue or e-mail melikeisilutal@gmail.com.
