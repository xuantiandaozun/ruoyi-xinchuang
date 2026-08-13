<template>
  <svg class="art" viewBox="0 0 800 900" preserveAspectRatio="xMidYMid slice" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <defs>
      <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#071422" />
        <stop offset="55%" stop-color="#0c1a2b" />
        <stop offset="100%" stop-color="#12344a" />
      </linearGradient>
      <linearGradient id="glow" x1="0" y1="0" x2="1" y2="0">
        <stop offset="0%" stop-color="#1e5f8a" stop-opacity="0" />
        <stop offset="70%" stop-color="#4b7fa1" stop-opacity="0.28" />
        <stop offset="100%" stop-color="#8eacc4" stop-opacity="0.4" />
      </linearGradient>
      <linearGradient id="far" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#1a3a52" />
        <stop offset="100%" stop-color="#122a3d" />
      </linearGradient>
      <linearGradient id="mid" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#163247" />
        <stop offset="100%" stop-color="#0e2233" />
      </linearGradient>
      <linearGradient id="near" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#0f2436" />
        <stop offset="100%" stop-color="#0a1826" />
      </linearGradient>
      <linearGradient id="water" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#0d2436" stop-opacity="0.2" />
        <stop offset="100%" stop-color="#071018" />
      </linearGradient>
    </defs>
    <rect width="800" height="900" fill="url(#sky)" />
    <ellipse cx="640" cy="430" rx="280" ry="90" fill="url(#glow)" />
    <path d="M0 430 C120 390 200 400 280 360 C360 320 420 340 500 300 C580 262 640 280 800 250 L800 520 L0 520 Z" fill="url(#far)" opacity="0.85" />
    <path d="M0 500 C90 470 170 490 250 455 C340 415 410 450 500 420 C590 392 670 410 800 380 L800 620 L0 620 Z" fill="url(#mid)" />
    <path d="M0 590 C80 570 140 585 210 560 C290 530 350 555 430 540 C530 520 620 545 800 510 L800 900 L0 900 Z" fill="url(#near)" />
    <rect x="0" y="640" width="800" height="260" fill="url(#water)" />
    <path d="M0 642 L800 642" stroke="#8eacc4" stroke-opacity="0.28" />
    <g fill="#0a1622">
      <polygon points="118,640 168,575 218,640" />
      <rect x="138" y="600" width="60" height="40" />
      <polygon points="230,640 310,548 390,640" />
      <rect x="262" y="592" width="96" height="48" />
      <rect x="286" y="568" width="16" height="28" fill="#8eacc4" fill-opacity="0.45" />
      <polygon points="420,640 455,605 520,605 555,640" />
      <rect x="438" y="612" width="100" height="28" />
    </g>
    <g fill="none" stroke="#9aafc2" stroke-opacity="0.18">
      <circle cx="620" cy="210" r="3" fill="#cfe0e8" fill-opacity="0.8" stroke="none" />
      <circle cx="680" cy="168" r="2" fill="#d7e4ee" fill-opacity="0.5" stroke="none" />
      <circle cx="540" cy="150" r="1.5" fill="#d7e4ee" fill-opacity="0.4" stroke="none" />
      <path d="M620 210 L680 168 L540 150" />
    </g>
  </svg>
</template>

<style scoped>
.art {
  width: 100%;
  height: 100%;
  display: block;
}
</style>
