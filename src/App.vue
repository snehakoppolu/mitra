<script setup>
import { onMounted, ref } from 'vue'

const activeFilter = ref('For you')
const filters = ['For you', 'Friends', 'Events']

const posts = ref([])
const postsLoading = ref(true)
const composerOpen = ref(false)
const postText = ref('')
const posting = ref(false)

async function loadPosts() {
  postsLoading.value = true
  try {
    const response = await fetch('/api/posts')
    if (!response.ok) throw new Error('Unable to load posts')
    posts.value = await response.json()
  } finally {
    postsLoading.value = false
  }
}

async function createPost() {
  const text = postText.value.trim()
  if (!text) return

  posting.value = true
  try {
    const response = await fetch('/api/posts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text }),
    })
    if (!response.ok) throw new Error('Unable to create post')
    await loadPosts()
    postText.value = ''
    composerOpen.value = false
  } finally {
    posting.value = false
  }
}

onMounted(loadPosts)
</script>

<template>
  <main class="shell">
    <aside class="sidebar">
      <a class="brand" href="#" aria-label="Mitra home">
        <span class="brand-mark">m</span>
        <span>Mitra</span>
      </a>

      <nav aria-label="Primary navigation">
        <a class="nav-item active" href="#"><span>⌂</span> Home</a>
        <a class="nav-item" href="#"><span>◉</span> Explore</a>
        <a class="nav-item" href="#"><span>♧</span> Communities</a>
        <a class="nav-item" href="#"><span>♡</span> Notifications</a>
      </nav>

      <button class="create-button" @click="composerOpen = true">Create a post</button>
    </aside>

    <section class="feed">
      <header class="feed-header">
        <div>
          <p class="eyebrow">Community</p>
          <h1>Good afternoon</h1>
        </div>
        <button class="avatar" aria-label="Open profile">S</button>
      </header>

      <div class="composer">
        <span class="composer-avatar">S</span>
        <button class="composer-input" @click="composerOpen = true">Share something with your community...</button>
        <button class="composer-add" aria-label="Add media">+</button>
      </div>

      <div class="filters" aria-label="Feed filters">
        <button
          v-for="filter in filters"
          :key="filter"
          :class="{ active: activeFilter === filter }"
          @click="activeFilter = filter"
        >
          {{ filter }}
        </button>
      </div>

      <p v-if="postsLoading" class="feed-status">Loading community posts...</p>
      <article v-for="post in posts" :key="post.id" class="post">
        <div class="post-avatar" :class="post.color">{{ post.initials }}</div>
        <div class="post-content">
          <div class="post-meta">
            <strong>{{ post.name }}</strong>
            <span>{{ post.handle }} · {{ post.time }}</span>
            <button aria-label="Post options">•••</button>
          </div>
          <p>{{ post.text }}</p>
          <div class="post-actions">
            <button aria-label="Comment">○ <span>12</span></button>
            <button aria-label="Repost">↗ <span>4</span></button>
            <button aria-label="Like">♡ <span>28</span></button>
          </div>
        </div>
      </article>
    </section>

    <aside class="right-panel">
      <section>
        <h2>Upcoming</h2>
        <div class="event">
          <div class="date"><strong>24</strong><span>FEB</span></div>
          <div><strong>Community walk</strong><p>Saturday, 9:00 AM</p></div>
        </div>
        <div class="event">
          <div class="date lavender"><strong>02</strong><span>MAR</span></div>
          <div><strong>Movie night</strong><p>Sunday, 7:30 PM</p></div>
        </div>
      </section>

      <section class="suggestions">
        <h2>People you may know</h2>
        <div class="person">
          <span class="person-avatar">R</span>
          <div><strong>Rohan</strong><p>Designer</p></div>
          <button aria-label="Follow Rohan">+</button>
        </div>
        <div class="person">
          <span class="person-avatar green">L</span>
          <div><strong>Leena</strong><p>Photographer</p></div>
          <button aria-label="Follow Leena">+</button>
        </div>
      </section>
    </aside>
  </main>

  <div v-if="composerOpen" class="modal-backdrop" @click.self="composerOpen = false">
    <section class="composer-modal" role="dialog" aria-modal="true" aria-labelledby="composer-title">
      <header>
        <h2 id="composer-title">Create a post</h2>
        <button aria-label="Close" @click="composerOpen = false">×</button>
      </header>
      <textarea
        v-model="postText"
        maxlength="500"
        placeholder="What would you like to share?"
        autofocus
      ></textarea>
      <footer>
        <span>{{ postText.length }}/500</span>
        <button :disabled="posting || !postText.trim()" @click="createPost">
          {{ posting ? 'Posting...' : 'Post' }}
        </button>
      </footer>
    </section>
  </div>
</template>
