# Polar Bookshop frontend

Vue 3, TypeScript, Vite, Tailwind CSS, and shadcn-vue. The storefront supports
catalog filtering, book details, Keycloak sign-in, ordering, and order history.

From the repository root, run `make compose-up` and open
[Polar Bookshop](http://localhost:9000). Edge Gateway serves the app and its
API on the same origin. Run `make frontend-up` from the root to rebuild the
frontend after changes while the backend is running.

To type-check and build the frontend with Node.js 24:

```sh
cd frontend
npm ci
npm run build
```

Generated shadcn-vue components live in `src/components/ui`. Use
`npx shadcn-vue@2.9.0 add <component>` from this directory to add components.
