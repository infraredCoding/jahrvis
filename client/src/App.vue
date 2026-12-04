<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="relative min-h-screen">
    <div class="pointer-events-none fixed inset-0 z-40 scanlines"></div>
    <div
      class="pointer-events-none fixed inset-0 z-30"
      style="box-shadow: inset 0 0 180px rgba(0, 0, 0, 0.75)"
    ></div>

    <header class="relative z-10 border-b border-waste-600/60 bg-waste-900/80 px-4 py-2.5">
      <nav class="mx-auto flex max-w-7xl items-center gap-4" aria-label="Main navigation">
        <span class="text-[10px] font-semibold uppercase tracking-[0.3em] text-bone-500">
          JAHRVIS
        </span>
        <RouterLink
          to="/"
          class="border-b-2 border-transparent px-1 py-1 text-[10px] font-semibold uppercase tracking-[0.18em] text-bone-500 transition-colors hover:text-bone-100"
          active-class="border-signal-500 text-signal-400"
        >
          Archive
        </RouterLink>
        <RouterLink
          to="/studies"
          class="border-b-2 border-transparent px-1 py-1 text-[10px] font-semibold uppercase tracking-[0.18em] text-bone-500 transition-colors hover:text-bone-100"
          active-class="border-signal-500 text-signal-400"
        >
          Studies
        </RouterLink>
        <RouterLink
          to="/shopping"
          class="border-b-2 border-transparent px-1 py-1 text-[10px] font-semibold uppercase tracking-[0.18em] text-bone-500 transition-colors hover:text-bone-100"
          active-class="border-signal-500 text-signal-400"
        >
          Shopping
        </RouterLink>
        <RouterLink
          to="/finance"
          class="border-b-2 border-transparent px-1 py-1 text-[10px] font-semibold uppercase tracking-[0.18em] text-bone-500 transition-colors hover:text-bone-100"
          active-class="border-signal-500 text-signal-400"
        >
          Finance
        </RouterLink>
      </nav>
    </header>

    <RouterView />
  </div>
</template>
