<script setup>
import { computed, onMounted, ref } from 'vue'

const questions = ref([])
const selected = ref(null)
const sort = ref('recent')
const search = ref('')
const activeTag = ref('')
const loading = ref(true)
const busy = ref(false)
const error = ref('')
const askOpen = ref(false)
const questionTitle = ref('')
const questionBody = ref('')
const questionTags = ref('')
const answerBody = ref('')

const visibleQuestions = computed(() => {
  let result = questions.value
  if (sort.value === 'unanswered') result = result.filter((item) => item.answerCount === 0)
  if (activeTag.value) result = result.filter((item) => item.tags.includes(activeTag.value))
  const query = search.value.trim().toLowerCase()
  if (query) {
    result = result.filter((item) =>
      [item.title, item.body, ...item.tags].some((value) => value.toLowerCase().includes(query)),
    )
  }
  if (sort.value === 'votes') result = [...result].sort((a, b) => b.votes - a.votes)
  return result
})

const recentQuestions = computed(() => [...questions.value].sort(
  (a, b) => new Date(b.createdAt) - new Date(a.createdAt),
).slice(0, 5))

const popularTags = computed(() => {
  const counts = new Map()
  questions.value.forEach((question) => question.tags.forEach((tag) => {
    counts.set(tag, (counts.get(tag) || 0) + 1)
  }))
  return [...counts.entries()]
    .sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0]))
    .slice(0, 8)
    .map(([tag]) => tag)
})

async function request(url, options) {
  const response = await fetch(url, options)
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.detail || body?.message || `Request failed (${response.status})`)
  }
  return response.status === 204 ? null : response.json()
}

async function loadQuestions() {
  loading.value = true
  error.value = ''
  try {
    questions.value = await request('/api/questions')
    if (selected.value) {
      const current = questions.value.find((question) => question.id === selected.value.question.id)
      if (current) selected.value.question = current
    }
  } catch (reason) {
    error.value = reason.message
  } finally {
    loading.value = false
  }
}

async function openQuestion(id) {
  error.value = ''
  try {
    selected.value = await request(`/api/questions/${id}`)
  } catch (reason) {
    error.value = reason.message
  }
}

async function askQuestion() {
  const title = questionTitle.value.trim()
  const body = questionBody.value.trim()
  if (!title || !body) return
  busy.value = true
  error.value = ''
  try {
    const created = await request('/api/questions', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title,
        body,
        tags: questionTags.value.split(',').map((tag) => tag.trim()).filter(Boolean),
      }),
    })
    questionTitle.value = ''
    questionBody.value = ''
    questionTags.value = ''
    askOpen.value = false
    sort.value = 'recent'
    activeTag.value = ''
    await loadQuestions()
    await openQuestion(created.id)
  } catch (reason) {
    error.value = reason.message
  } finally {
    busy.value = false
  }
}

async function vote(id) {
  error.value = ''
  try {
    const updated = await request(`/api/questions/${id}/vote`, { method: 'PUT' })
    const index = questions.value.findIndex((item) => item.id === id)
    if (index >= 0) questions.value[index] = { ...questions.value[index], votes: updated.votes }
    if (selected.value?.question.id === id) selected.value.question.votes = updated.votes
  } catch (reason) {
    error.value = reason.message
  }
}

async function answerQuestion() {
  const body = answerBody.value.trim()
  if (!body || !selected.value) return
  busy.value = true
  error.value = ''
  try {
    await request(`/api/questions/${selected.value.question.id}/answers`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ body }),
    })
    answerBody.value = ''
    await loadQuestions()
    await openQuestion(selected.value.question.id)
  } catch (reason) {
    error.value = reason.message
  } finally {
    busy.value = false
  }
}

function timeAgo(value) {
  const minutes = Math.max(1, Math.floor((Date.now() - new Date(value)) / 60000))
  if (minutes < 60) return `${minutes}m ago`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}h ago`
  return `${Math.floor(hours / 24)}d ago`
}

function excerpt(value) {
  return value.length > 150 ? `${value.slice(0, 150)}…` : value
}

onMounted(loadQuestions)
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <a class="brand" href="#" @click.prevent="selected = null">
        <span class="brand-mark">m</span><span>Mitra</span>
      </a>
      <label class="search-box">
        <span aria-hidden="true">⌕</span>
        <input v-model="search" aria-label="Search questions" placeholder="Search questions..." />
        <kbd>⌘ K</kbd>
      </label>
      <div class="profile"><span class="profile-avatar">S</span><span>Sneha</span><span class="chevron">⌄</span></div>
    </header>

    <div class="layout">
      <aside class="left-nav">
        <p class="nav-label">MENU</p>
        <button class="nav-link" :class="{ selected: !activeTag && sort === 'recent' }" @click="selected = null; activeTag = ''; sort = 'recent'">
          <span>▦</span> All questions
        </button>
        <button class="nav-link" :class="{ selected: sort === 'unanswered' }" @click="selected = null; sort = 'unanswered'">
          <span>◷</span> Unanswered
        </button>
        <button class="nav-link" :class="{ selected: sort === 'votes' }" @click="selected = null; sort = 'votes'">
          <span>↗</span> Top voted
        </button>
        <div class="nav-divider"></div>
        <p class="nav-label">YOUR SPACE</p>
        <button class="nav-link" @click="askOpen = true"><span>＋</span> Ask a question</button>
        <section class="sidebar-card">
          <div class="sidebar-card-icon">✦</div>
          <strong>Good questions<br />build great things.</strong>
          <p>Share what you’re learning and help the community grow.</p>
          <button @click="askOpen = true">Ask your first question <span>→</span></button>
        </section>
        <footer class="nav-footer">About · Community · Help<br /><span>© 2026 Mitra</span></footer>
      </aside>

      <main class="main-content">
        <div v-if="error" class="error-banner" role="alert">
          {{ error }} <button aria-label="Dismiss error" @click="error = ''">×</button>
        </div>

        <template v-if="selected">
          <div class="breadcrumbs">
            <button @click="selected = null">Questions</button><span>/</span><span>Question details</span>
          </div>
          <div class="detail-heading">
            <div>
              <p class="eyebrow">COMMUNITY QUESTION</p>
              <h1>{{ selected.question.title }}</h1>
              <div class="question-byline">
                <span>Asked {{ timeAgo(selected.question.createdAt) }}</span>
                <span>by <strong>{{ selected.question.author }}</strong></span>
                <span>{{ selected.question.views }} views</span>
              </div>
            </div>
            <button class="primary-button" @click="askOpen = true">＋ Ask question</button>
          </div>

          <div class="detail-tags">
            <button v-for="tag in selected.question.tags" :key="tag" class="tag" @click="activeTag = tag; selected = null">
              {{ tag }}
            </button>
          </div>

          <article class="question-detail-card">
            <div class="vote-column">
              <button aria-label="Upvote question" @click="vote(selected.question.id)">▲</button>
              <strong>{{ selected.question.votes }}</strong>
              <span>votes</span>
            </div>
            <div class="detail-body">
              <p>{{ selected.question.body }}</p>
              <div class="author-card"><span class="mini-avatar">{{ selected.question.author.charAt(0) }}</span>
                <span>Asked by <strong>{{ selected.question.author }}</strong></span>
              </div>
            </div>
          </article>

          <section class="answers-section">
            <div class="section-title-row">
              <h2>{{ selected.answers.length }} {{ selected.answers.length === 1 ? 'Answer' : 'Answers' }}</h2>
              <span class="accepted-hint">Help the community — share what you know</span>
            </div>
            <article v-for="answer in selected.answers" :key="answer.id" class="answer-card">
              <div class="accepted-mark" aria-label="Answer">↳</div>
              <div>
                <p>{{ answer.body }}</p>
                <div class="answer-byline">Answered {{ timeAgo(answer.createdAt) }} by <strong>{{ answer.author }}</strong></div>
              </div>
            </article>
            <form class="answer-form" @submit.prevent="answerQuestion">
              <h3>Your answer</h3>
              <textarea v-model="answerBody" rows="5" maxlength="5000" placeholder="Share a helpful, clear answer..."></textarea>
              <div class="form-actions"><span>Be kind and keep it constructive.</span>
                <button class="primary-button" :disabled="busy || !answerBody.trim()">{{ busy ? 'Posting...' : 'Post your answer' }}</button>
              </div>
            </form>
          </section>
        </template>

        <template v-else>
          <div class="welcome-banner">
            <div>
              <p class="eyebrow">MITRA COMMUNITY</p>
              <h1>A place to learn<br />and share together.</h1>
              <p class="welcome-copy">Ask questions, find thoughtful answers, and help each other grow.</p>
              <button class="primary-button" @click="askOpen = true">＋ Ask a question</button>
            </div>
            <div class="welcome-art" aria-hidden="true">
              <div class="art-orbit orbit-one"></div><div class="art-orbit orbit-two"></div>
              <div class="art-spark">✦</div><div class="art-bubble">?</div><div class="art-dot"></div>
            </div>
          </div>

          <div class="feed-heading">
            <div>
              <p class="eyebrow">THE COMMUNITY</p>
              <h2>{{ activeTag ? `Questions tagged “${activeTag}”` : 'Explore questions' }}</h2>
            </div>
            <button class="outline-button" @click="askOpen = true">＋ Ask question</button>
          </div>

          <div class="feed-toolbar">
            <span><strong>{{ visibleQuestions.length }}</strong> questions</span>
            <div class="sort-tabs" aria-label="Sort questions">
              <button :class="{ active: sort === 'recent' }" @click="sort = 'recent'">Recent</button>
              <button :class="{ active: sort === 'votes' }" @click="sort = 'votes'">Top voted</button>
              <button :class="{ active: sort === 'unanswered' }" @click="sort = 'unanswered'">Unanswered</button>
            </div>
          </div>

          <p v-if="loading" class="empty-state">Loading questions…</p>
          <p v-else-if="!visibleQuestions.length" class="empty-state">No questions found. Try a different search or ask the first one.</p>
          <article v-for="question in visibleQuestions" :key="question.id" class="question-row">
            <div class="question-stats">
              <button class="list-vote" :aria-label="`Upvote ${question.title}`" @click="vote(question.id)">
                <span>▲</span><strong>{{ question.votes }}</strong><small>votes</small>
              </button>
              <div class="answer-count" :class="{ answered: question.answerCount }">
                <strong>{{ question.answerCount }}</strong><small>answers</small>
              </div>
              <div class="view-count"><strong>{{ question.views }}</strong><small>views</small></div>
            </div>
            <div class="question-summary">
              <button class="question-title" @click="openQuestion(question.id)">{{ question.title }}</button>
              <p>{{ excerpt(question.body) }}</p>
              <div class="question-footer">
                <div class="tags">
                  <button v-for="tag in question.tags" :key="tag" class="tag" @click="activeTag = tag">{{ tag }}</button>
                </div>
                <span class="asked-by">{{ question.author }} · {{ timeAgo(question.createdAt) }}</span>
              </div>
            </div>
          </article>
        </template>
      </main>

      <aside class="right-sidebar">
        <section class="side-section">
          <div class="side-heading"><h2>{{ selected ? 'Related questions' : 'Recent questions' }}</h2><span class="spark">✳</span></div>
          <div v-if="selected && !selected.related.length" class="side-empty">No related questions yet.</div>
          <button
            v-for="item in (selected ? selected.related : recentQuestions)"
            :key="item.id"
            class="recent-item"
            @click="openQuestion(item.id)"
          >
            <span class="recent-bullet">↗</span>
            <span><strong>{{ item.title }}</strong><small>{{ item.answerCount }} answers · {{ item.votes }} votes</small></span>
          </button>
        </section>
        <section class="side-section tags-section">
          <div class="side-heading"><h2>Popular topics</h2><button v-if="activeTag" class="clear-tag" @click="activeTag = ''">Clear</button></div>
          <div class="popular-tags">
            <button v-for="tag in popularTags"
              :key="tag" class="tag" :class="{ 'tag-active': activeTag === tag }" @click="activeTag = activeTag === tag ? '' : tag">
              {{ tag }}
            </button>
          </div>
          <button class="all-topics" @click="activeTag = ''">Browse all questions <span>→</span></button>
        </section>
        <div class="help-card"><span>✦</span><strong>Have a question?</strong>
          <p>There’s a good chance someone here can help.</p>
          <button @click="askOpen = true">Ask the community <span>→</span></button>
        </div>
      </aside>
    </div>

    <div v-if="askOpen" class="modal-backdrop" @click.self="askOpen = false">
      <section class="ask-modal" role="dialog" aria-modal="true" aria-labelledby="ask-title">
        <header><div><p class="eyebrow">COMMUNITY Q&A</p><h2 id="ask-title">Ask a question</h2></div>
          <button class="close-button" aria-label="Close" @click="askOpen = false">×</button></header>
        <label class="field-label">Title <span>Be specific and imagine you’re asking another person</span>
          <input v-model="questionTitle" maxlength="200" placeholder="e.g. How do I share state between Vue components?" />
        </label>
        <label class="field-label">Details <span>Include what you tried and what you expected</span>
          <textarea v-model="questionBody" maxlength="5000" rows="6" placeholder="Add enough detail so others can help..."></textarea>
        </label>
        <label class="field-label">Topics <span>Separate tags with commas (up to 5)</span>
          <input v-model="questionTags" placeholder="vue, javascript, state-management" />
        </label>
        <footer><span>{{ questionTitle.length }}/200 · {{ questionBody.length }}/5000</span>
          <button class="primary-button" :disabled="busy || !questionTitle.trim() || !questionBody.trim()" @click="askQuestion">
            {{ busy ? 'Publishing...' : 'Publish question' }}
          </button>
        </footer>
      </section>
    </div>
  </div>
</template>
