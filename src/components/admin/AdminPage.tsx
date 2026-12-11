'use client';

import { FormEvent, useEffect, useState } from 'react';
import { apiUrl, type SiteContent } from '../../lib/content';

const editableKeys = ['site', 'members', 'concerts', 'sponsors', 'recruit', 'setlists', 'notices', 'homeTexts'];

export default function AdminPage() {
  const [authenticated, setAuthenticated] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [selectedKey, setSelectedKey] = useState('site');
  const [value, setValue] = useState('');
  const [content, setContent] = useState<SiteContent | null>(null);
  const [video, setVideo] = useState({ id: '', name: '', artist: '', youtubeUrl: '', drumYoutubeUrl: '', sortOrder: 0 });
  const [message, setMessage] = useState('');

  const loadContent = async () => {
    const response = await fetch(apiUrl('/api/admin/content'), { credentials: 'include' });
    if (!response.ok) return false;
    const next = await response.json() as SiteContent;
    setContent(next);
    setValue(JSON.stringify(next[selectedKey as keyof SiteContent] ?? {}, null, 2));
    return true;
  };

  useEffect(() => {
    fetch(apiUrl('/api/auth/me'), { credentials: 'include' })
      .then((response) => {
        if (response.ok) {
          setAuthenticated(true);
          void loadContent();
        }
      })
      .catch(() => undefined);
  }, []);

  useEffect(() => {
    if (content) setValue(JSON.stringify(content[selectedKey as keyof SiteContent] ?? {}, null, 2));
  }, [selectedKey, content]);

  const login = async (event: FormEvent) => {
    event.preventDefault();
    setMessage('');
    const response = await fetch(apiUrl('/api/auth/login'), {
      method: 'POST',
      credentials: 'include',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    });
    if (!response.ok) {
      setMessage('로그인에 실패했습니다.');
      return;
    }
    setAuthenticated(true);
    setPassword('');
    await loadContent();
  };

  const save = async () => {
    let parsed: unknown;
    try {
      parsed = JSON.parse(value);
    } catch {
      setMessage('JSON 형식이 올바르지 않습니다.');
      return;
    }
    const csrf = document.cookie.split('; ').find((item) => item.startsWith('habitus_admin_csrf='))?.split('=')[1] ?? '';
    const response = await fetch(apiUrl(`/api/admin/content/${selectedKey}`), {
      method: 'PUT',
      credentials: 'include',
      headers: { 'Content-Type': 'application/json', 'X-CSRF-Token': decodeURIComponent(csrf) },
      body: JSON.stringify(parsed),
    });
    setMessage(response.ok ? '저장했습니다. 공개 페이지를 새로고침하면 반영됩니다.' : '저장에 실패했습니다.');
    if (response.ok) await loadContent();
  };

  const saveVideo = async (event: FormEvent) => {
    event.preventDefault();
    const csrf = document.cookie.split('; ').find((item) => item.startsWith('habitus_admin_csrf='))?.split('=')[1] ?? '';
    const response = await fetch(apiUrl('/api/admin/archive-videos'), {
      method: 'POST',
      credentials: 'include',
      headers: { 'Content-Type': 'application/json', 'X-CSRF-Token': decodeURIComponent(csrf) },
      body: JSON.stringify(video),
    });
    setMessage(response.ok ? '영상을 저장했습니다.' : 'YouTube URL 또는 입력값을 확인하세요.');
    if (response.ok) {
      setVideo({ id: '', name: '', artist: '', youtubeUrl: '', drumYoutubeUrl: '', sortOrder: 0 });
      await loadContent();
    }
  };

  if (!authenticated) {
    return (
      <main className="admin-page">
        <form className="admin-card" onSubmit={login}>
          <h1>HABITUS 관리자</h1>
          <label>아이디<input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required /></label>
          <label>비밀번호<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required /></label>
          <button type="submit">로그인</button>
          {message && <p role="alert">{message}</p>}
        </form>
      </main>
    );
  }

  return (
    <main className="admin-page">
      <section className="admin-card admin-card--wide">
        <h1>HABITUS 콘텐츠 관리</h1>
        <p>이미지는 Git에 보존되며, 아래 텍스트와 목록만 DB에서 관리합니다.</p>
        <div className="admin-tabs">
          {editableKeys.map((key) => <button key={key} type="button" className={selectedKey === key ? 'active' : ''} onClick={() => setSelectedKey(key)}>{key}</button>)}
        </div>
        <textarea value={value} onChange={(e) => setValue(e.target.value)} rows={18} spellCheck={false} />
        <button type="button" onClick={save}>콘텐츠 저장</button>
        <hr />
        <h2>아카이브 영상 등록</h2>
        <form className="admin-video-form" onSubmit={saveVideo}>
          {(['id', 'name', 'artist', 'youtubeUrl', 'drumYoutubeUrl', 'sortOrder'] as const).map((field) => (
            <label key={field}>{field}<input value={video[field]} onChange={(e) => setVideo({ ...video, [field]: field === 'sortOrder' ? Number(e.target.value) : e.target.value })} required={field !== 'drumYoutubeUrl'} /></label>
          ))}
          <button type="submit">영상 저장</button>
        </form>
        {message && <p role="status">{message}</p>}
      </section>
    </main>
  );
}
