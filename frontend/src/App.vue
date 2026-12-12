<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ArrowDown, ArrowRight, BookOpen, LogIn, Package, Search, ShoppingBag } from '@lucide/vue'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { get, post, getCsrf, ApiError } from '@/api'
import heroImage from '@/assets/bookshop.webp'

interface Book {
  isbn: string
  title: string
  author: string
  price: number
  publisher: string | null
}

interface Order {
  id: number
  isbn: string
  title: string
  price: number
  quantity: number
  status: string
}

const books = ref<Book[]>([])
const orders = ref<Order[]>([])
const user = ref<{ username: string } | null>(null)
const query = ref('')
const sort = ref('title')
const loading = ref(true)
const catalogError = ref('')
const accountError = ref('')
const selectedBook = ref<Book | null>(null)
const quantity = ref(1)
const placingOrder = ref(false)
const orderError = ref('')
const confirmation = ref('')
const ordersOpen = ref(false)
const ordersLoading = ref(false)
const ordersError = ref('')
const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' })
const signIn = '/oauth2/authorization/keycloak'

const visibleBooks = computed(() => {
  const term = query.value.trim().toLowerCase()
  return books.value
    .filter(book => [book.title, book.author, book.isbn, book.publisher].some(value => value?.toLowerCase().includes(term)))
    .sort((a, b) => {
      if (sort.value === 'price-low') return a.price - b.price
      if (sort.value === 'price-high') return b.price - a.price
      return a.title.localeCompare(b.title)
    })
})

async function loadCatalog() {
  loading.value = true
  catalogError.value = ''
  try {
    books.value = await get<Book[]>('/books')
  } catch (error) {
    catalogError.value = (error as Error).message
  } finally {
    loading.value = false
  }
}

async function loadUser() {
  try {
    user.value = await get<{ username: string }>('/user')
  } catch (error) {
    if (!(error instanceof ApiError && error.status === 401)) {
      accountError.value = 'Your account status could not be loaded.'
    }
  }
}

function showBook(book: Book) {
  selectedBook.value = book
  quantity.value = 1
  orderError.value = ''
}

async function placeOrder() {
  const book = selectedBook.value
  if (!book || placingOrder.value) return
  orderError.value = ''
  placingOrder.value = true
  try {
    const order = await post<Order>('/orders', { isbn: book.isbn, quantity: quantity.value })
    confirmation.value = `Order #${order.id} for ${book.title} was submitted.`
    selectedBook.value = null
  } catch (error) {
    orderError.value = (error as Error).message
  } finally {
    placingOrder.value = false
  }
}

async function loadOrders() {
  ordersOpen.value = true
  ordersLoading.value = true
  ordersError.value = ''
  try {
    orders.value = (await get<Order[]>('/orders')).sort((a, b) => b.id - a.id)
  } catch (error) {
    ordersError.value = (error as Error).message
  } finally {
    ordersLoading.value = false
  }
}

async function signOut() {
  accountError.value = ''
  try {
    const csrf = await getCsrf()
    const form = document.createElement('form')
    form.method = 'POST'
    form.action = '/logout'
    const field = document.createElement('input')
    field.type = 'hidden'
    field.name = csrf.parameterName
    field.value = csrf.token
    form.append(field)
    document.body.append(form)
    form.submit()
  } catch (error) {
    accountError.value = (error as Error).message
  }
}

onMounted(() => {
  void loadCatalog()
  void loadUser()
})
</script>

<template>
  <header class="site-header">
    <div class="frame header-inner">
      <a href="/" class="brand"><BookOpen aria-hidden="true" :size="22" /> Polar Bookshop</a>
      <nav aria-label="Main navigation">
        <a class="catalog-link" href="#catalog">Catalog</a>
        <template v-if="user">
          <Button variant="ghost" @click="loadOrders"><Package aria-hidden="true" /> My orders</Button>
          <Button variant="outline" @click="signOut">Sign out</Button>
        </template>
        <Button v-else as="a" :href="signIn" variant="outline"><LogIn aria-hidden="true" /> Sign in</Button>
      </nav>
    </div>
  </header>

  <main class="frame">
    <section class="hero" aria-labelledby="page-title">
      <div class="hero-copy">
        <h1 id="page-title">Good books.<br />Better software.</h1>
        <p>Explore books on software development, architecture, and the craft of building well.</p>
        <Button as="a" href="#catalog" size="lg" class="hero-action">
          Browse the catalog <ArrowDown aria-hidden="true" />
        </Button>
      </div>
      <img :src="heroImage" alt="" width="1200" height="800" fetchpriority="high" />
    </section>

    <p v-if="accountError" role="alert" class="notice error">{{ accountError }}</p>
    <p v-if="confirmation" role="status" class="notice">{{ confirmation }}</p>

    <section id="catalog" class="catalog" aria-labelledby="catalog-title">
      <div class="catalog-heading">
        <div>
          <h2 id="catalog-title">The catalog</h2>
          <p v-if="!loading && !catalogError" aria-live="polite">
            {{ visibleBooks.length }} {{ visibleBooks.length === 1 ? 'title' : 'titles' }}
          </p>
        </div>
        <div class="controls">
          <label class="search">
            <Search aria-hidden="true" :size="17" />
            <Input v-model="query" type="search" aria-label="Search books" placeholder="Search title, author, or ISBN" />
          </label>
          <select v-model="sort" aria-label="Sort books" class="sort">
            <option value="title">Title A–Z</option>
            <option value="price-low">Price low to high</option>
            <option value="price-high">Price high to low</option>
          </select>
        </div>
      </div>
      <p v-if="loading" class="notice" role="status">Loading books…</p>
      <div v-else-if="catalogError" class="notice error" role="alert">
        <p>{{ catalogError }}</p>
        <Button variant="outline" @click="loadCatalog">Try again</Button>
      </div>
      <p v-else-if="!visibleBooks.length" class="notice">
        {{ query.trim() ? 'No books match your search.' : 'The catalog is empty.' }}
      </p>
      <div v-else class="book-grid">
        <Card v-for="book in visibleBooks" :key="book.isbn" class="book-card">
          <div class="book-cover" aria-hidden="true">
            <div class="book-jacket">
              <BookOpen :size="16" />
              <span>{{ book.title }}</span>
              <small>{{ book.author }}</small>
            </div>
          </div>
          <div class="book-info">
            <h3>{{ book.title }}</h3>
            <p>{{ book.author }}</p>
            <div class="book-actions">
              <strong>{{ money.format(book.price) }}</strong>
              <Button size="sm" variant="outline" :aria-label="`View ${book.title}`" @click="showBook(book)">
                View book <ArrowRight aria-hidden="true" />
              </Button>
            </div>
          </div>
        </Card>
      </div>
    </section>
  </main>

  <footer class="frame footer"><BookOpen aria-hidden="true" :size="18" /> Polar Bookshop</footer>

  <Dialog :open="!!selectedBook" @update:open="open => { if (!open && !placingOrder) selectedBook = null }">
    <DialogContent v-if="selectedBook">
      <DialogHeader>
        <DialogTitle>{{ selectedBook.title }}</DialogTitle>
        <DialogDescription>{{ selectedBook.author }}</DialogDescription>
      </DialogHeader>
      <dl class="book-details">
        <div><dt>ISBN</dt><dd>{{ selectedBook.isbn }}</dd></div>
        <div v-if="selectedBook.publisher"><dt>Publisher</dt><dd>{{ selectedBook.publisher }}</dd></div>
        <div><dt>Price</dt><dd>{{ money.format(selectedBook.price) }}</dd></div>
      </dl>
      <form v-if="user" class="order-form" @submit.prevent="placeOrder">
        <label for="quantity">Quantity</label>
        <select id="quantity" v-model.number="quantity" class="sort">
          <option v-for="count in 5" :key="count" :value="count">{{ count }}</option>
        </select>
        <Button type="submit" :disabled="placingOrder">
          <ShoppingBag aria-hidden="true" /> {{ placingOrder ? 'Placing order…' : 'Place order' }}
        </Button>
      </form>
      <Button v-else as="a" :href="signIn"><LogIn aria-hidden="true" /> Sign in to order</Button>
      <p v-if="orderError" role="alert" class="error">{{ orderError }}</p>
    </DialogContent>
  </Dialog>

  <Dialog v-model:open="ordersOpen">
    <DialogContent>
      <DialogHeader>
        <DialogTitle>My orders</DialogTitle>
        <DialogDescription>Check the status of your book orders.</DialogDescription>
      </DialogHeader>
      <p v-if="ordersLoading" role="status">Loading orders…</p>
      <p v-else-if="ordersError" class="error" role="alert">{{ ordersError }}</p>
      <p v-else-if="!orders.length">You have no orders yet.</p>
      <ul v-else class="orders-list">
        <li v-for="order in orders" :key="order.id">
          <div><strong>{{ order.title || order.isbn }}</strong><p>#{{ order.id }} · Qty {{ order.quantity }} · {{ money.format(order.price * order.quantity) }}</p></div>
          <Badge variant="secondary">{{ order.status }}</Badge>
        </li>
      </ul>
      <Button variant="outline" :disabled="ordersLoading" @click="loadOrders">Refresh orders</Button>
    </DialogContent>
  </Dialog>
</template>
