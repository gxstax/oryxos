<script setup lang="ts">
import { computed } from 'vue'
import { useData, withBase } from 'vitepress'
import { enContent, zhContent } from '../home-content'

const { lang } = useData()
const content = computed(() => lang.value.toLowerCase().startsWith('zh') ? zhContent : enContent)
const isZh = computed(() => lang.value.toLowerCase().startsWith('zh'))

function resolveLink(path: string) {
  return path.startsWith('http') ? path : withBase(path)
}
</script>

<template>
  <main class="oryx-home">
    <section class="oryx-hero" aria-labelledby="oryx-hero-title">
      <div class="oryx-grid-glow" aria-hidden="true" />
      <div class="oryx-ember-glow" aria-hidden="true" />
      <div class="oryx-shell oryx-hero-layout">
        <div class="oryx-hero-copy">
          <p class="oryx-status-pill">
            <span aria-hidden="true" />
            {{ content.hero.badge }}
          </p>

          <h1 id="oryx-hero-title" class="oryx-hero-heading">
            <svg class="oryx-horns" viewBox="0 0 64 64" aria-hidden="true" focusable="false">
              <path d="M 11 5 C 16 22 22 40 27 56 L 31 56 C 25 40 19 23 15 8 Z" />
              <path d="M 53 5 C 48 22 42 40 37 56 L 33 56 C 39 40 45 23 49 8 Z" />
              <path class="oryx-horn-ember" d="M 32 13 L 37 18 L 32 23 L 27 18 Z" />
            </svg>
            <span class="oryx-wordmark">Oryx<span class="oryx-wordmark-os">OS</span></span>
          </h1>

          <p class="oryx-hero-tagline">{{ content.hero.tagline }}</p>
          <p class="oryx-hero-description">{{ content.hero.description }}</p>
          <div class="oryx-actions">
            <a
              v-for="action in content.hero.actions"
              :key="action.label"
              :class="['oryx-button', action.primary ? 'oryx-button-primary' : 'oryx-button-secondary']"
              :href="resolveLink(action.href)"
            >
              {{ action.label }}
              <svg v-if="action.primary" aria-hidden="true" viewBox="0 0 16 16">
                <path d="M3 8h9M9 4.5 12.5 8 9 11.5" />
              </svg>
            </a>
          </div>
          <ul class="oryx-tech-list" aria-label="Technology stack">
            <li v-for="item in content.hero.meta" :key="item">{{ item }}</li>
          </ul>
        </div>

        <aside class="oryx-signal-panel" :aria-label="content.hero.signalLabel">
          <div class="oryx-panel-heading">
            <span>{{ content.hero.signalLabel }}</span>
            <span class="oryx-panel-index">00 / FOUNDATION</span>
          </div>
          <dl class="oryx-signal-list">
            <div v-for="signal in content.hero.signals" :key="signal.key">
              <dt>{{ signal.key }}</dt>
              <dd>
                <span :class="['oryx-signal-dot', `is-${signal.state}`]" aria-hidden="true" />
                {{ signal.value }}
              </dd>
            </div>
          </dl>
        </aside>
      </div>
    </section>

    <section class="oryx-formula" aria-label="The north star">
      <div class="oryx-shell">
        <p class="oryx-eyebrow">{{ content.formula.eyebrow }}</p>
        <div class="oryx-formula-equation">
          <template v-for="(ing, i) in content.formula.ingredients" :key="ing">
            <span class="oryx-formula-ing">{{ ing }}</span>
            <span v-if="i < content.formula.ingredients.length - 1" class="oryx-formula-op" aria-hidden="true">+</span>
          </template>
          <span class="oryx-formula-eq" aria-hidden="true">=</span>
          <span class="oryx-formula-result">{{ content.formula.result }}</span>
        </div>
        <p class="oryx-formula-caption">{{ content.formula.caption }}</p>
      </div>
    </section>

    <section class="oryx-section oryx-rationale" aria-labelledby="oryx-rationale-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading oryx-section-heading-split">
          <div>
            <p class="oryx-eyebrow">{{ content.rationale.eyebrow }}</p>
            <h2 id="oryx-rationale-title">{{ content.rationale.title }}</h2>
          </div>
          <p>{{ content.rationale.description }}</p>
        </header>
        <div class="oryx-rationale-track">
          <article v-for="item in content.rationale.items" :key="item.index" class="oryx-rationale-card">
            <span class="oryx-large-index" aria-hidden="true">{{ item.index }}</span>
            <div>
              <h3>{{ item.title }}</h3>
              <p>{{ item.description }}</p>
              <span class="oryx-card-note">{{ item.note }}</span>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-architecture" aria-labelledby="oryx-architecture-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading oryx-section-heading-split">
          <div>
            <p class="oryx-eyebrow">{{ content.architecture.eyebrow }}</p>
            <h2 id="oryx-architecture-title">{{ content.architecture.title }}</h2>
          </div>
          <p>{{ content.architecture.description }}</p>
        </header>
        <div class="oryx-architecture-layout">
          <ol class="oryx-layer-list">
            <li v-for="layer in content.architecture.layers" :key="layer.index">
              <span>{{ layer.index }}</span>
              <div>
                <h3>{{ layer.name }}</h3>
                <p>{{ layer.detail }}</p>
              </div>
            </li>
          </ol>
          <figure class="oryx-architecture-figure">
            <div class="oryx-architecture-scroll" tabindex="0">
              <img :src="withBase('/images/oryxos-architecture.svg')" :alt="content.architecture.alt">
            </div>
            <figcaption>
              <a :href="resolveLink(isZh ? '/zh/docs/architecture' : '/docs/architecture')">
                {{ content.labels.architectureImage }}
                <svg aria-hidden="true" viewBox="0 0 16 16">
                  <path d="M3 8h9M9 4.5 12.5 8 9 11.5" />
                </svg>
              </a>
            </figcaption>
          </figure>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-capabilities" aria-labelledby="oryx-capabilities-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading">
          <p class="oryx-eyebrow">{{ content.capabilities.eyebrow }}</p>
          <h2 id="oryx-capabilities-title">{{ content.capabilities.title }}</h2>
          <p>{{ content.capabilities.description }}</p>
        </header>
        <div class="oryx-capability-list">
          <article v-for="(item, index) in content.capabilities.items" :key="item.index" :class="['oryx-capability-item', index === 1 && 'is-emphasis']">
            <div class="oryx-capability-number">{{ item.index }}</div>
            <div class="oryx-capability-copy">
              <div class="oryx-card-heading">
                <h3>{{ item.title }}</h3>
                <span>{{ content.labels.planned }}</span>
              </div>
              <p>{{ item.description }}</p>
              <small>{{ item.detail }}</small>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-principles" aria-labelledby="oryx-principles-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading oryx-section-heading-split">
          <div>
            <p class="oryx-eyebrow">{{ content.principles.eyebrow }}</p>
            <h2 id="oryx-principles-title">{{ content.principles.title }}</h2>
          </div>
          <p>{{ content.principles.description }}</p>
        </header>
        <div class="oryx-principle-grid">
          <article v-for="(item, index) in content.principles.items" :key="item.title">
            <span>{{ String(index + 1).padStart(2, '0') }}</span>
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
          </article>
        </div>
        <div class="oryx-security-panel">
          <div class="oryx-security-intro">
            <p class="oryx-eyebrow">SECURITY FOUNDATION</p>
            <h3>{{ content.principles.securityTitle }}</h3>
            <p>{{ content.principles.securityDescription }}</p>
          </div>
          <ol class="oryx-security-flow">
            <li v-for="item in content.principles.securityItems" :key="item.key">
              <span>{{ item.key }}</span>
              <div>
                <h4>{{ item.title }}</h4>
                <p>{{ item.description }}</p>
              </div>
            </li>
          </ol>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-scenarios" aria-labelledby="oryx-scenarios-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading">
          <p class="oryx-eyebrow">{{ content.scenarios.eyebrow }}</p>
          <h2 id="oryx-scenarios-title">{{ content.scenarios.title }}</h2>
          <p>{{ content.scenarios.description }}</p>
        </header>
        <div class="oryx-scenario-grid">
          <article v-for="(item, index) in content.scenarios.items" :key="item.title">
            <div class="oryx-scenario-topline">
              <span>{{ String(index + 1).padStart(2, '0') }}</span>
              <small>{{ content.labels.target }}</small>
            </div>
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
          </article>
        </div>
      </div>
    </section>

    <section class="oryx-section oryx-progress" aria-labelledby="oryx-progress-title">
      <div class="oryx-shell">
        <header class="oryx-section-heading oryx-section-heading-split">
          <div>
            <p class="oryx-eyebrow">{{ content.progress.eyebrow }}</p>
            <h2 id="oryx-progress-title">{{ content.progress.title }}</h2>
          </div>
          <p>{{ content.progress.description }}</p>
        </header>
        <div class="oryx-progress-layout">
          <div class="oryx-progress-summary">
            <section>
              <div class="oryx-progress-titleline">
                <span class="oryx-signal-dot is-ready" aria-hidden="true" />
                <h3>{{ content.progress.readyTitle }}</h3>
              </div>
              <ul>
                <li v-for="item in content.progress.readyItems" :key="item">{{ item }}</li>
              </ul>
            </section>
            <section>
              <div class="oryx-progress-titleline">
                <span class="oryx-signal-dot is-planned" aria-hidden="true" />
                <h3>{{ content.progress.plannedTitle }}</h3>
              </div>
              <ul>
                <li v-for="item in content.progress.plannedItems" :key="item">{{ item }}</li>
              </ul>
            </section>
          </div>
          <div class="oryx-terminal" aria-label="Build and run commands">
            <div class="oryx-terminal-bar">
              <span>{{ content.progress.commandsTitle }}</span>
              <i aria-hidden="true" />
            </div>
            <div class="oryx-command-stack">
              <div v-for="command in content.progress.commands" :key="command.label">
                <span>{{ command.label }}</span>
                <code><b aria-hidden="true">$</b>{{ command.command }}</code>
              </div>
            </div>
          </div>
        </div>
        <p class="oryx-progress-note">
          <span>{{ content.labels.current }}</span>
          {{ content.progress.note }}
        </p>
      </div>
    </section>

    <section class="oryx-cta" aria-labelledby="oryx-cta-title">
      <div class="oryx-shell oryx-cta-inner">
        <p class="oryx-eyebrow">{{ content.cta.eyebrow }}</p>
        <h2 id="oryx-cta-title">{{ content.cta.title }}</h2>
        <p>{{ content.cta.description }}</p>
        <div class="oryx-actions">
          <a
            v-for="action in content.cta.actions"
            :key="action.label"
            :class="['oryx-button', action.primary ? 'oryx-button-primary' : 'oryx-button-secondary']"
            :href="resolveLink(action.href)"
          >
            {{ action.label }}
          </a>
        </div>
      </div>
    </section>

    <footer class="oryx-footer">
      <div class="oryx-shell">
        <a class="oryx-footer-brand" :href="resolveLink(isZh ? '/zh/' : '/')" aria-label="OryxOS home">
          <svg class="oryx-footer-mark" viewBox="0 0 64 64" aria-hidden="true">
            <path d="M 11 5 C 16 22 22 40 27 56 L 31 56 C 25 40 19 23 15 8 Z" />
            <path d="M 53 5 C 48 22 42 40 37 56 L 33 56 C 39 40 45 23 49 8 Z" />
            <path class="oryx-horn-ember" d="M 32 13 L 37 18 L 32 23 L 27 18 Z" />
          </svg>
          OryxOS
        </a>
        <p>{{ content.footer.note }}</p>
        <nav aria-label="Footer">
          <a v-for="link in content.footer.links" :key="link.label" :href="resolveLink(link.href)">{{ link.label }}</a>
        </nav>
      </div>
    </footer>
  </main>
</template>
