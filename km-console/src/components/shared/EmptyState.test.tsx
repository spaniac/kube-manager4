import { render, screen } from '@testing-library/react';
import { EmptyState } from './EmptyState';

describe('EmptyState', () => {
  it('renders the title', () => {
    render(<EmptyState title="No resources found" />);
    expect(screen.getByText('No resources found')).toBeInTheDocument();
  });

  it('renders the description when provided', () => {
    render(<EmptyState title="No resources found" description="Try creating one." />);
    expect(screen.getByText('Try creating one.')).toBeInTheDocument();
  });

  it('does not render a description element when description is not provided', () => {
    render(<EmptyState title="No resources found" />);
    expect(screen.queryByText(/Try creating/)).toBeNull();
  });

  it('renders the default Inbox icon when no icon is provided', () => {
    const { container } = render(<EmptyState title="Empty" />);
    // lucide-react renders an <svg> for the Inbox icon
    expect(container.querySelector('svg')).toBeInTheDocument();
  });

  it('renders a custom icon when provided', () => {
    const CustomIcon = () => <span data-testid="custom-icon">icon</span>;
    render(<EmptyState title="Empty" icon={<CustomIcon />} />);
    expect(screen.getByTestId('custom-icon')).toBeInTheDocument();
  });

  it('renders the action when provided', () => {
    render(<EmptyState title="Empty" action={<button>Create resource</button>} />);
    expect(screen.getByRole('button', { name: 'Create resource' })).toBeInTheDocument();
  });
});
