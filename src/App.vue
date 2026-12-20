<script setup>
import { ref } from 'vue'

const activeFilter = ref('For you')
const filters = ['For you', 'Friends', 'Events']

const posts = [
  {
    name: 'Aarav',
    handle: '@aarav',
    time: '12m',
    initials: 'A',
    color: 'coral',
    text: 'Found the coziest little cafe for our catch-up this weekend.',
  },
  {
    name: 'Maya',
    handle: '@maya',
    time: '28m',
    initials: 'M',
    color: 'violet',
    text: 'Everyone showed up for the park cleanup! Mitra makes planning feel easy.',
  },
]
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

      <button class="create-button">Create a post</button>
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
        <button class="composer-input">Share something with your community...</button>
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

      <article v-for="post in posts" :key="post.handle" class="post">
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
</template>
