import { lazy, Suspense } from 'react';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';

const MonacoEditor = lazy(() => import('@monaco-editor/react'));

type YamlEditorProps = {
  value: string;
  onChange?: (value: string) => void;
  readOnly?: boolean;
  height?: string;
};

export function YamlEditor({
  value,
  onChange,
  readOnly = false,
  height = '400px',
}: YamlEditorProps) {
  return (
    <Suspense fallback={<LoadingSkeleton type="chart" />}>
      <MonacoEditor
        height={height}
        language="yaml"
        theme="vs-dark"
        value={value}
        onChange={(val) => onChange?.(val ?? '')}
        options={{
          readOnly,
          minimap: { enabled: false },
          scrollBeyondLastLine: false,
          fontSize: 13,
          tabSize: 2,
          wordWrap: 'on',
          automaticLayout: true,
        }}
      />
    </Suspense>
  );
}
