'use client';

import { useEffect, useState } from 'react';

export type ArchiveVideo = {
  id: string;
  name: string;
  artist: string;
  youtubeUrl: string;
  drumYoutubeUrl: string;
  sortOrder: number;
};

export type SiteContent = {
  site?: {
    intro?: { ko?: string; en?: string };
    footerPhone?: string;
    contactEmail?: string;
    instagramUrl?: string;
    youtubeUrl?: string;
    applicationUrl?: string;
  };
  members?: Record<string, string[]>;
  concerts?: Record<string, Record<string, Record<string, string>>>;
  sponsors?: Record<string, Array<{ name: string; category?: string; area?: string; link?: string }>>;
  recruit?: Record<string, Record<string, string>>;
  setlists?: Record<string, unknown>;
  notices?: Record<string, string[]>;
  archiveVideos?: ArchiveVideo[];
};

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080';

export function apiUrl(path: string) {
  return `${API_URL}${path}`;
}

export function useSiteContent() {
  const [content, setContent] = useState<SiteContent | null>(null);

  useEffect(() => {
    let active = true;
    if (typeof fetch !== 'function') return () => { active = false; };
    fetch(apiUrl('/api/content'), { credentials: 'include' })
      .then((response) => (response.ok ? response.json() : null))
      .then((value: SiteContent | null) => {
        if (active && value) setContent(value);
      })
      .catch(() => {
        // The existing bundled content remains the intentional offline fallback.
      });
    return () => {
      active = false;
    };
  }, []);

  return content;
}
