import { render, screen } from '@testing-library/react';
import { StatusBadge } from './StatusBadge';

describe('StatusBadge', () => {
  it('renders the status text', () => {
    render(<StatusBadge status="Running" />);
    expect(screen.getByText('Running')).toBeInTheDocument();
  });

  it('applies green classes for Running status', () => {
    render(<StatusBadge status="Running" />);
    const el = screen.getByText('Running');
    expect(el.className).toContain('bg-green-100');
    expect(el.className).toContain('text-green-800');
  });

  it('applies red classes for Failed status', () => {
    render(<StatusBadge status="Failed" />);
    const el = screen.getByText('Failed');
    expect(el.className).toContain('bg-red-100');
    expect(el.className).toContain('text-red-800');
  });

  it('applies yellow classes for Pending status', () => {
    render(<StatusBadge status="Pending" />);
    const el = screen.getByText('Pending');
    expect(el.className).toContain('bg-yellow-100');
    expect(el.className).toContain('text-yellow-800');
  });

  it('applies gray classes for Unknown status', () => {
    render(<StatusBadge status="Unknown" />);
    const el = screen.getByText('Unknown');
    expect(el.className).toContain('bg-gray-100');
    expect(el.className).toContain('text-gray-800');
  });

  it('falls back to Unknown variant for unrecognized status', () => {
    render(<StatusBadge status="SomeWeirdStatus" />);
    const el = screen.getByText('SomeWeirdStatus');
    expect(el.className).toContain('bg-gray-100');
    expect(el.className).toContain('text-gray-800');
  });

  it('applies a custom className alongside the variant classes', () => {
    render(<StatusBadge status="Running" className="my-custom-class" />);
    const el = screen.getByText('Running');
    expect(el.className).toContain('my-custom-class');
    expect(el.className).toContain('bg-green-100');
  });

  it('applies orange classes for Terminating status', () => {
    render(<StatusBadge status="Terminating" />);
    const el = screen.getByText('Terminating');
    expect(el.className).toContain('bg-orange-100');
    expect(el.className).toContain('text-orange-800');
  });
});
