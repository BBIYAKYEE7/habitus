import type { Metadata, Viewport } from 'next';
import type { ReactNode } from 'react';
import './global.css';
import '../src/index.css';
import '../src/App.css';
import '../src/ArchivePage.css';
import '../src/ConcertInfoPage.css';
import '../src/ConcertPopup.css';
import '../src/RecruitPage.css';
import '../src/SetlistPage.css';
import '../src/mobile.css';

export const metadata: Metadata = {
  title: 'Habitus',
  description: 'HABITUS 정기공연 2025 - 공연 정보 및 세트리스트',
  icons: {
    icon: '/logo.svg',
    apple: '/image/logo.png',
  },
  manifest: '/manifest.json',
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  themeColor: '#e2572d',
};

export default function RootLayout({
  children,
}: Readonly<{
  children: ReactNode;
}>) {
  return (
    <html lang="ko">
      <head>
        <link
          rel="stylesheet"
          href="https://cdn.jsdelivr.net/gh/orioncactus/pretendard/dist/web/static/pretendard.css"
        />
      </head>
      <body>{children}</body>
    </html>
  );
}
