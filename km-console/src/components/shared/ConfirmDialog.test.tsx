import { render, screen, fireEvent } from '@testing-library/react';
import { ConfirmDialog } from './ConfirmDialog';

function renderDialog(overrides: Partial<React.ComponentProps<typeof ConfirmDialog>> = {}) {
  const defaults = {
    open: true,
    onOpenChange: vi.fn(),
    title: 'Delete resource',
    description: 'Are you sure you want to delete this resource?',
    onConfirm: vi.fn(),
  };
  return render(<ConfirmDialog {...defaults} {...overrides} />);
}

describe('ConfirmDialog', () => {
  it('does not render dialog content when open is false', () => {
    renderDialog({ open: false });
    expect(screen.queryByText('Delete resource')).toBeNull();
  });

  it('renders title and description when open is true', () => {
    renderDialog();
    expect(screen.getByText('Delete resource')).toBeInTheDocument();
    expect(screen.getByText('Are you sure you want to delete this resource?')).toBeInTheDocument();
  });

  it('renders default confirm label "확인" and cancel label "취소"', () => {
    renderDialog();
    expect(screen.getByText('확인')).toBeInTheDocument();
    expect(screen.getByText('취소')).toBeInTheDocument();
  });

  it('renders custom confirm and cancel labels when provided', () => {
    renderDialog({ confirmLabel: 'Delete', cancelLabel: 'Go back' });
    expect(screen.getByText('Delete')).toBeInTheDocument();
    expect(screen.getByText('Go back')).toBeInTheDocument();
  });

  it('calls onConfirm when the confirm button is clicked', () => {
    const onConfirm = vi.fn();
    renderDialog({ onConfirm });
    fireEvent.click(screen.getByText('확인'));
    expect(onConfirm).toHaveBeenCalledTimes(1);
  });

  it('applies destructive classes on the confirm button when variant is destructive', () => {
    renderDialog({ variant: 'destructive' });
    const confirmBtn = screen.getByText('확인');
    expect(confirmBtn.className).toContain('bg-[hsl(var(--destructive))]');
  });
});
