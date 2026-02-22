import { cn } from '@/lib/utils/cn';

describe('cn', () => {
  it('returns a single class unchanged', () => {
    expect(cn('text-red-500')).toBe('text-red-500');
  });

  it('merges multiple classes', () => {
    expect(cn('text-red-500', 'bg-blue-200')).toBe('text-red-500 bg-blue-200');
  });

  it('handles conditional classes (truthy)', () => {
    const isActive = true;
    expect(cn('base', isActive && 'active')).toBe('base active');
  });

  it('filters out falsy values', () => {
    const isHidden = false;
    expect(cn('base', isHidden && 'hidden', null, undefined, '')).toBe('base');
  });

  it('resolves Tailwind conflicts — last padding wins', () => {
    expect(cn('p-4', 'p-2')).toBe('p-2');
  });

  it('handles array input', () => {
    expect(cn(['text-sm', 'font-bold'])).toBe('text-sm font-bold');
  });
});
