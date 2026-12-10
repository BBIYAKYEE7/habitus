import type { AnchorHTMLAttributes, ReactNode } from 'react';
import { act, fireEvent, render, screen } from '@testing-library/react';
import MainPage from './MainPage';

jest.mock('next/link', () => ({
  __esModule: true,
  default: ({
    href,
    children,
    ...props
  }: AnchorHTMLAttributes<HTMLAnchorElement> & { href: string; children: ReactNode }) => (
    <a href={href} {...props}>{children}</a>
  ),
}));

let onIntersection: IntersectionObserverCallback;
let observerOptions: IntersectionObserverInit | undefined;
let observerInstance: MockIntersectionObserver;
let disconnect: jest.Mock;
const scrollIntoView = jest.fn();

class MockIntersectionObserver implements IntersectionObserver {
  readonly root = null;
  readonly rootMargin = '';
  readonly scrollMargin = '';
  readonly thresholds: number[] = [];
  readonly disconnect: jest.Mock;
  readonly observe = jest.fn();
  readonly unobserve = jest.fn();

  constructor(callback: IntersectionObserverCallback, options?: IntersectionObserverInit) {
    onIntersection = callback;
    observerOptions = options;
    this.disconnect = disconnect;
    observerInstance = this;
  }

  takeRecords(): IntersectionObserverEntry[] {
    return [];
  }
}

beforeEach(() => {
  localStorage.clear();
  scrollIntoView.mockClear();
  Element.prototype.scrollIntoView = scrollIntoView;
  disconnect = jest.fn();
  window.IntersectionObserver = MockIntersectionObserver;
});

test('reveals tall concert sections on entry and again on return', () => {
  const { container, unmount } = render(<MainPage />);
  const concerts = container.querySelector('#concerts');
  if (!concerts) throw new Error('Concert section was not rendered');
  expect(observerOptions?.threshold).toBe(0);
  act(() => onIntersection([{ target: concerts, isIntersecting: true, intersectionRatio: 0.2 } as IntersectionObserverEntry], observerInstance));
  expect(concerts).toHaveClass('is-visible');
  expect(concerts.querySelector('a')).toHaveAttribute('href', '/concert-info/2026');
  act(() => onIntersection([{ target: concerts, isIntersecting: false, intersectionRatio: 0 } as IntersectionObserverEntry], observerInstance));
  expect(concerts).toHaveClass('is-leaving');
  act(() => onIntersection([{ target: concerts, isIntersecting: true, intersectionRatio: 0.1 } as IntersectionObserverEntry], observerInstance));
  expect(concerts).toHaveClass('is-visible');
  expect(concerts).not.toHaveClass('is-leaving');
  unmount();
  expect(disconnect).toHaveBeenCalled();
});

test('mobile menu and side navigation both scroll to concerts', () => {
  const { container } = render(<MainPage />);
  fireEvent.click(screen.getByRole('button', { name: '메뉴 열기' }));
  const mobileNav = container.querySelector('.MobileNav');
  const concertLink = container.querySelector('.MobileNav__link:nth-child(3)');
  if (!mobileNav || !concertLink) throw new Error('Mobile navigation was not rendered');
  expect(mobileNav).toHaveClass('is-open');
  fireEvent.click(concertLink);
  expect(scrollIntoView.mock.instances[0]).toBe(container.querySelector('#concerts'));
  expect(mobileNav).not.toHaveClass('is-open');
  fireEvent.click(screen.getByRole('button', { name: 'concerts 섹션으로 이동' }));
  expect(scrollIntoView.mock.instances[1]).toBe(container.querySelector('#concerts'));
});
