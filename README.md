# TicketFlow

A small help desk app. A team creates a workspace, invites people, and passes support tickets around until they're done.

There are three roles. Owners and admins create tickets and assign them. Agents work on the ones they get.

A ticket usually goes like this:

open → assigned → accepted → in progress → resolved → closed

It doesn't always go straight. An agent can decline a ticket or put it on hold, and a resolved or closed one can be reopened.

**What's special?** An agent can have only one active ticket across all workspaces. TicketFlow checks if the agent is busy, and a unique key in MySQL enforces the rule if two teams assign tickets at the same time.

## Built with

Spring Boot, MySQL and Flyway on the backend. Vue 3, TypeScript, PrimeVue and Tailwind on the frontend.

## Running it

You'll need Java, Node.js and MySQL running.

Start the backend:

```bash
cd backend
export DB_PASSWORD=your_mysql_password
./mvnw spring-boot:run
```

It creates the `ticketflow` database if it isn't there. If your MySQL user isn't `root`, set `DB_USER` too.

Then the frontend, in another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the link Vite prints.
