import { render } from '@testing-library/react';
import { LoadingSkeleton } from './LoadingSkeleton';

// Skeleton renders a <div> with animate-pulse class; count them via that class.
function countSkeletons(container: HTMLElement): number {
  return container.querySelectorAll('.animate-pulse').length;
}

describe('LoadingSkeleton', () => {
  it('table type renders header skeleton plus count row skeletons (default count=5 → 6 total)', () => {
    const { container } = render(<LoadingSkeleton type="table" />);
    expect(countSkeletons(container)).toBe(6); // 1 header + 5 rows
  });

  it('card-grid type renders count card skeletons (default count=5)', () => {
    const { container } = render(<LoadingSkeleton type="card-grid" />);
    expect(countSkeletons(container)).toBe(5);
  });

  it('detail type renders exactly 3 skeletons', () => {
    const { container } = render(<LoadingSkeleton type="detail" />);
    expect(countSkeletons(container)).toBe(3);
  });

  it('chart type renders exactly 1 skeleton', () => {
    const { container } = render(<LoadingSkeleton type="chart" />);
    expect(countSkeletons(container)).toBe(1);
  });

  it('custom count overrides the default for table type', () => {
    const { container } = render(<LoadingSkeleton type="table" count={3} />);
    expect(countSkeletons(container)).toBe(4); // 1 header + 3 rows
  });
});
