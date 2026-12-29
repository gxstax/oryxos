<script setup lang="ts">
import { computed } from 'vue'
import { useData, withBase } from 'vitepress'
import { enContent, zhContent } from '../home-content'

const { lang } = useData()
const content = computed(() => lang.value.toLowerCase().startsWith('zh') ? zhContent : enContent)

function resolveLink(path: string) {
  return path.startsWith('http') ? path : withBase(path)
}
</script>

<template>
  <main class="oryx-home">
    <section class="oryx-hero">
      <div class="oryx-container oryx-hero-inner">
        <div class="oryx-status">
          <span class="oryx-status-dot" aria-hidden="true" />
          {{ content.hero.badge }}
        </div>
        <h1>{{ content.hero.title }}</h1>
        <p class="oryx-hero-tagline">{{ content.hero.tagline }}</p>
        <p class="oryx-hero-description">{{ content.hero.description }}</p>
        <div class="oryx-actions">
          <a
            v-for="action in content.hero.actions"
            :key="action.label"
            :class="['oryx-button', action.primary ? 'oryx-button-primary' : 'oryx-button-ghost']"
            :href="resolveLink(action.href)"
          >
            {{ action.label }}
          </a>
        </div>
        <div class="oryx-meta">
          <span v-for="item in content.hero.meta" :key="item">{{ item }}</span>
        </div>
      </div>
      <div class="oryx-container oryx-container-wide oryx-preview-wrap">
        <div class="oryx-preview-glow" aria-hidden="true" />
        <div class="oryx-preview" :aria-label="content.hero.preview.alt" role="img">
          <div class="oryx-preview-bar">
            <div class="oryx-preview-dots" aria-hidden="true"><i /><i /><i /></div>
            <span>oryxos / runtime</span>
            <span class="oryx-preview-bar-state">{{ content.hero.preview.state }}</span>
          </div>
          <div class="oryx-preview-body">
            <aside class="oryx-preview-sidebar">
              <span class="oryx-preview-mark">O<span>·</span></span>
              <span class="oryx-preview-sidebar-label">{{ content.hero.preview.sidebarLabel }}</span>
              <span
                v-for="(item, index) in content.hero.preview.sidebarItems"
                :key="item"
                :class="['oryx-preview-sidebar-item', index === 0 && 'is-active']"
              >{{ item }}</span>
              <span class="oryx-preview-sidebar-bottom">ORYXOS / 0.1</span>
            </aside>
            <div class="oryx-preview-main">
              <div class="oryx-preview-heading">
                <div>
                  <span class="oryx-preview-kicker">{{ content.hero.preview.kicker }}</span>
                  <strong>{{ content.hero.preview.title }}</strong>
                </div>
                <span class="oryx-preview-concept">{{ content.hero.preview.concept }}</span>
              </div>
              <div class="oryx-preview-flow">
                <div v-for="(step, index) in content.hero.preview.steps" :key="step.label" class="oryx-preview-step">
                  <span class="oryx-preview-step-index">0{{ index + 1 }}</span>
                  <span class="oryx-preview-step-icon" aria-hidden="true">{{ step.icon }}</span>
                  <strong>{{ step.label }}</strong>
                  <small>{{ step.detail }}</small>
                </div>
              </div>
              <div class="oryx-preview-log">
                <div class="oryx-preview-log-header">
                  <span>{{ content.hero.preview.logTitle }}</span>
                  <span class="oryx-preview-live">{{ content.hero.preview.logStatus }}</span>
                </div>
                <div v-for="line in content.hero.preview.lines" :key="line.tag" class="oryx-preview-log-line">
                  <span>{{ line.tag }}</span><code>{{ line.text }}</code>
                </div>
              </div>
              <div class="oryx-preview-footnote">{{ content.hero.preview.footnote }}</div>
            </div>
          </div>
        </div>
        <p class="oryx-preview-caption">{{ content.hero.preview.caption }}</p>
      </div>
    </section>

    <section class="oryx-section">
      <div class="oryx-container oryx-problem-grid">
        <div class="oryx-problem-copy">
          <p class="oryx-eyebrow">{{ content.problems.eyebrow }}</p>
          <h2>{{ content.problems.title }}</h2>
          <p class="oryx-section-description">{{ content.problems.description }}</p>
          <div class="oryx-problem-points">
            <article v-for="point in content.problems.points" :key="point.title">
              <h3>{{ point.title }}</h3>
              <p>{{ point.description }}</p>
            </article>
          </div>
        </div>
        <div class="oryx-comparison-stack">
          <article
            v-for="comparison in content.problems.comparisons"
            :key="comparison.label"
            :class="['oryx-comparison-card', comparison.positive && 'is-positive']"
          >
            <p class="oryx-comparison-label">{{ comparison.label }}</p>
            <ul>
              <li v-for="item in comparison.items" :key="item">
                <span aria-hidden="true">{{ comparison.positive ? '✓' : '×' }}</span>
                {{ item }}
              </li>
            </ul>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-section-architecture">
      <div class="oryx-container">
        <header class="oryx-section-header">
          <p class="oryx-eyebrow">{{ content.architecture.eyebrow }}</p>
          <h2>{{ content.architecture.title }}</h2>
          <p>{{ content.architecture.description }}</p>
        </header>
        <div class="oryx-architecture-frame">
          <img :src="withBase(content.architecture.image)" :alt="content.architecture.alt">
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-section-muted">
      <div class="oryx-container oryx-container-wide">
        <header class="oryx-section-header">
          <p class="oryx-eyebrow">{{ content.capabilities.eyebrow }}</p>
          <h2>{{ content.capabilities.title }}</h2>
          <p>{{ content.capabilities.description }}</p>
        </header>
        <div class="oryx-capability-grid">
          <article v-for="item in content.capabilities.items" :key="item.title" class="oryx-capability-card">
            <div class="oryx-card-topline">
              <span class="oryx-card-icon">{{ item.icon }}</span>
              <span class="oryx-plan-label">{{ item.status }}</span>
            </div>
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
            <pre><code>{{ item.code }}</code></pre>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section">
      <div class="oryx-container">
        <header class="oryx-section-header">
          <p class="oryx-eyebrow">{{ content.scenarios.eyebrow }}</p>
          <h2>{{ content.scenarios.title }}</h2>
          <p>{{ content.scenarios.description }}</p>
        </header>
        <div class="oryx-scenario-grid">
          <article v-for="(item, index) in content.scenarios.items" :key="item.title" class="oryx-scenario-card">
            <span class="oryx-scenario-number">{{ String(index + 1).padStart(2, '0') }}</span>
            <div>
              <h3>{{ item.title }}</h3>
              <p>{{ item.description }}</p>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-section-muted">
      <div class="oryx-container">
        <header class="oryx-section-header">
          <p class="oryx-eyebrow">{{ content.access.eyebrow }}</p>
          <h2>{{ content.access.title }}</h2>
          <p>{{ content.access.description }}</p>
        </header>
        <div class="oryx-access-grid">
          <article
            v-for="item in content.access.items"
            :key="item.title"
            :class="['oryx-access-card', item.featured && 'is-featured']"
          >
            <span class="oryx-access-icon">{{ item.icon }}</span>
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
            <div class="oryx-command-list">
              <code v-for="line in item.lines" :key="line">{{ line }}</code>
            </div>
            <div class="oryx-badge-list">
              <span v-for="badge in item.badges" :key="badge">{{ badge }}</span>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section">
      <div class="oryx-container">
        <header class="oryx-section-header">
          <p class="oryx-eyebrow">{{ content.overview.eyebrow }}</p>
          <h2>{{ content.overview.title }}</h2>
          <p>{{ content.overview.description }}</p>
        </header>
        <div class="oryx-overview-groups">
          <section v-for="group in content.overview.groups" :key="group.title" class="oryx-overview-group">
            <h3>{{ group.title }}</h3>
            <div v-for="row in group.rows" :key="row.key" class="oryx-overview-row">
              <code>{{ row.key }}</code>
              <span>{{ row.value }}</span>
            </div>
          </section>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-section-muted oryx-final-cta">
      <div class="oryx-cta-inner">
        <p class="oryx-eyebrow">{{ content.cta.badge }}</p>
        <h2>{{ content.cta.title }}</h2>
        <p>{{ content.cta.description }}</p>
        <pre><code>{{ content.cta.command }}</code></pre>
        <div class="oryx-actions">
          <a
            v-for="action in content.cta.actions"
            :key="action.label"
            :class="['oryx-button', action.primary ? 'oryx-button-primary' : 'oryx-button-ghost']"
            :href="resolveLink(action.href)"
          >
            {{ action.label }}
          </a>
        </div>
      </div>
    </section>
  </main>
</template>
