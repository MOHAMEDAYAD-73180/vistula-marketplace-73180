# Deployment guide – step by step

Free services: **GitHub** (code) → **Supabase** (database) → **Render** (runs the app).
Total time: about 30 minutes.

---

## Step 1 – Test it on your laptop first

1. Unzip the project, e.g. to `C:\vistula-marketplace-73180`
2. NetBeans → **File → Open Project** → choose the folder (it shows as a Maven project)
3. Right-click the project → **Run**. The first run downloads libraries, which takes a few minutes.
4. Open http://localhost:8080 and check that 5 products appear under **Our products**.
   The orange section says *"Partner API URL is not configured"*. That is expected for now.

> If NetBeans uses JDK 26 and the build fails: **Tools → Java Platforms** → add JDK 17 or 21, then **Project Properties → Build → Compile → Java Platform**.

---

## Step 2 – Put it on GitHub (new, separate repository)

1. https://github.com/new while logged in as **mohamedayad-73180**
2. Name: `vistula-marketplace-73180` · **Public** · do **not** add a README
3. Upload the project, using either option:
   - **IntelliJ/NetBeans:** Team/Git → Initialize repository → commit all → Push to `https://github.com/mohamedayad-73180/vistula-marketplace-73180.git`
   - **Browser:** on the empty repo page click **"uploading an existing file"** and drag in everything inside the project folder (`src`, `pom.xml`, `Dockerfile`, `README.md`...). Do not upload `target` or `data`.

---

## Step 3 – Create the database (Supabase)

1. https://supabase.com/dashboard → **New project**
   - Name: `marketplace-73180` · choose a database password and **save it** · Region: Central EU (Frankfurt)
2. When it's ready: click **Connect** (top of the project page) → choose **Session pooler**
   You'll see something like:
   ```
   postgresql://postgres.abcdefghijk:[YOUR-PASSWORD]@aws-0-eu-central-1.pooler.supabase.com:5432/postgres
   ```
3. Split it into 3 values for Render:

| Render variable | Value |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://aws-0-eu-central-1.pooler.supabase.com:5432/postgres?sslmode=require` *(use your host)* |
| `DATABASE_USERNAME` | `postgres.abcdefghijk` *(the part before the `:`)* |
| `DATABASE_PASSWORD` | the password from step 1 |

> Use the **Session pooler** and not "Direct connection". Render can't reach the direct address.
> You don't need to create tables yourself. The app creates the `products` table on first start.

---

## Step 4 – Deploy the app (Render)

1. https://render.com → sign in with **GitHub**
2. **New + → Web Service** → pick the repo `vistula-marketplace-73180`
3. Settings:
   - **Name:** `vistula-marketplace-73180`, which gives the URL `https://vistula-marketplace-73180.onrender.com`
   - **Language:** Docker
   - **Region:** Frankfurt
   - **Instance type:** Free
4. **Environment Variables** → add:
   - `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` (from step 3)
   - `PARTNER_NAME` = `Assil's Shop`
   - `PARTNER_API_URL` = *(leave out for now, add it in step 5)*
5. **Create Web Service**. The first build takes about 5–10 minutes. Wait for **"Your service is live"**.
6. Open `https://vistula-marketplace-73180.onrender.com` and `.../api/products`.

---

## Step 5 – Connect with your partner

1. Send your partner:
   - your API URL: `https://vistula-marketplace-73180.onrender.com/api/products`
   - the file `API_CONTRACT.md` (their `/api/products` must return the same JSON fields)
2. When their app is online, in Render → your service → **Environment** → add
   `PARTNER_API_URL` = `https://THEIR-APP-URL` (no `/api/products` at the end, no trailing `/`)
   Save. Render restarts the app.
3. Open your page. The orange section should say **● Connected** and list their products.
4. Check that **their** page shows **your** products as well, so the integration works in both directions.

If their endpoint is not `/api/products`, also set `PARTNER_PRODUCTS_PATH` (e.g. `/products`).

---

## Step 6 – Screenshots and README

Save the screenshots in `docs/screenshots/` with these names (the README already links them):

1. `01-both-sections.png`: your page with both sections filled
2. `02-crud.png`: adding or editing a product
3. `03-partner-down.png`: partner unavailable while your products still work (temporarily set `PARTNER_API_URL` to a wrong address, take the screenshot, then set it back)
4. `04-api-json.png`: `https://...onrender.com/api/products` in the browser
5. `05-partner-shows-mine.png`: the partner's page showing your products

Then fill in the ⚠️ links at the top of `README.md` and push.

---

## Step 7 – Submit on Platon

1. `https://github.com/mohamedayad-73180/vistula-marketplace-73180`
2. `https://vistula-marketplace-73180.onrender.com`
3. Your partner's deployed URL

Keep both apps running until the grade is awarded. Before a demo, open both sites once and wait about 1 minute, because free Render apps sleep after 15 minutes without traffic.
