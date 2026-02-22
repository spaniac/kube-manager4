import {
  formatBytes,
  formatCpu,
  formatAge,
  parseK8sQuantity,
  formatPercentage,
} from '@/lib/utils/format';

describe('formatBytes', () => {
  it('returns "0 B" for 0 bytes', () => {
    expect(formatBytes(0)).toBe('0 B');
  });

  it('formats bytes (< 1024)', () => {
    expect(formatBytes(512)).toBe('512.0 B');
  });

  it('formats kibibytes (Ki)', () => {
    expect(formatBytes(1024)).toBe('1.0 Ki');
  });

  it('formats mebibytes (Mi)', () => {
    expect(formatBytes(1024 ** 2)).toBe('1.0 Mi');
  });

  it('formats gibibytes (Gi)', () => {
    expect(formatBytes(1024 ** 3)).toBe('1.0 Gi');
  });

  it('formats tebibytes (Ti)', () => {
    expect(formatBytes(1024 ** 4)).toBe('1.0 Ti');
  });

  it('formats fractional Mi correctly', () => {
    expect(formatBytes(1536 * 1024)).toBe('1.5 Mi');
  });

  it('respects custom decimals = 0', () => {
    expect(formatBytes(1024, 0)).toBe('1 Ki');
  });

  it('respects custom decimals = 3', () => {
    expect(formatBytes(1024 ** 2 * 1.5, 3)).toBe('1.500 Mi');
  });
});

describe('formatCpu', () => {
  it('formats milli-cores below 1000', () => {
    expect(formatCpu(500)).toBe('500m');
  });

  it('formats milli-cores at exactly 1000 as 1.0 cores', () => {
    expect(formatCpu(1000)).toBe('1.0');
  });

  it('formats milli-cores above 1000 as cores', () => {
    expect(formatCpu(2500)).toBe('2.5');
  });

  it('formats 0 milli-cores', () => {
    expect(formatCpu(0)).toBe('0m');
  });
});

describe('formatAge', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2024-06-01T12:00:00Z'));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('returns "0s" for a future date', () => {
    expect(formatAge('2024-06-01T13:00:00Z')).toBe('0s');
  });

  it('formats seconds', () => {
    expect(formatAge('2024-06-01T11:59:45Z')).toBe('15s');
  });

  it('formats minutes', () => {
    expect(formatAge('2024-06-01T11:55:00Z')).toBe('5m');
  });

  it('formats hours', () => {
    expect(formatAge('2024-06-01T09:00:00Z')).toBe('3h');
  });

  it('formats days', () => {
    expect(formatAge('2024-05-29T12:00:00Z')).toBe('3d');
  });

  it('formats exactly 59 seconds as seconds', () => {
    expect(formatAge('2024-06-01T11:59:01Z')).toBe('59s');
  });

  it('formats exactly 60 seconds as 1m', () => {
    expect(formatAge('2024-06-01T11:59:00Z')).toBe('1m');
  });
});

describe('parseK8sQuantity', () => {
  it('parses milli-core suffix "m"', () => {
    expect(parseK8sQuantity('500m')).toBe(0.5);
  });

  it('parses bare integer (no suffix)', () => {
    expect(parseK8sQuantity('4')).toBe(4);
  });

  it('parses decimal value', () => {
    expect(parseK8sQuantity('1.5')).toBe(1.5);
  });

  it('parses Ki suffix', () => {
    expect(parseK8sQuantity('1Ki')).toBe(1024);
  });

  it('parses Mi suffix', () => {
    expect(parseK8sQuantity('1Mi')).toBe(1024 ** 2);
  });

  it('parses Gi suffix', () => {
    expect(parseK8sQuantity('2Gi')).toBe(2 * 1024 ** 3);
  });

  it('returns 0 for invalid input', () => {
    expect(parseK8sQuantity('invalid')).toBe(0);
  });

  it('returns 0 for empty string', () => {
    expect(parseK8sQuantity('')).toBe(0);
  });
});

describe('formatPercentage', () => {
  it('formats percentage with default 1 decimal', () => {
    expect(formatPercentage(75.5)).toBe('75.5%');
  });

  it('formats percentage with 0 decimals', () => {
    expect(formatPercentage(75.5, 0)).toBe('76%');
  });

  it('formats percentage with 2 decimals', () => {
    expect(formatPercentage(33.333, 2)).toBe('33.33%');
  });

  it('formats 0%', () => {
    expect(formatPercentage(0)).toBe('0.0%');
  });

  it('formats 100%', () => {
    expect(formatPercentage(100)).toBe('100.0%');
  });
});
