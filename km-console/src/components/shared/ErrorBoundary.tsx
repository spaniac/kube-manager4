import { Component, type ReactNode } from 'react';
import { Button } from '@/components/ui/button';

type ErrorBoundaryProps = {
  children: ReactNode;
  fallback?: ReactNode;
};

type ErrorBoundaryState = {
  hasError: boolean;
  error: Error | null;
};

export class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  override state: ErrorBoundaryState = { hasError: false, error: null };

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return { hasError: true, error };
  }

  override render() {
    if (this.state.hasError) {
      return (
        this.props.fallback ?? (
          <div className="flex flex-col items-center justify-center gap-4 p-8">
            <h2 className="text-xl font-semibold">문제가 발생했습니다</h2>
            <p className="text-[hsl(var(--muted-foreground))]">{this.state.error?.message}</p>
            <Button onClick={() => this.setState({ hasError: false, error: null })}>
              다시 시도
            </Button>
          </div>
        )
      );
    }
    return this.props.children;
  }
}
