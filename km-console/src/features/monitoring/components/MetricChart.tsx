import {
  ResponsiveContainer,
  LineChart,
  AreaChart,
  BarChart,
  Line,
  Area,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
} from 'recharts';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import type { MetricResult } from '../types/monitoring';

type MetricChartProps = {
  title: string;
  data: MetricResult[];
  chartType?: 'line' | 'area' | 'bar';
  height?: number;
};

const COLORS = [
  'hsl(220, 70%, 50%)',
  'hsl(142, 71%, 45%)',
  'hsl(38, 92%, 50%)',
  'hsl(0, 84%, 60%)',
  'hsl(262, 83%, 58%)',
  'hsl(190, 90%, 50%)',
];

export function MetricChart({ title, data, chartType = 'line', height = 300 }: MetricChartProps) {
  const chartData = transformData(data);
  const seriesKeys = getSeriesKeys(data);

  const renderChart = () => {
    const commonProps = {
      data: chartData,
      margin: { top: 5, right: 20, bottom: 5, left: 0 },
    };

    const xAxisProps = {
      dataKey: 'time',
      tickFormatter: (value: string) => {
        const date = new Date(value);
        return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
      },
      tick: { fontSize: 12 },
    };

    const yAxisProps = {
      tick: { fontSize: 12 },
      width: 60,
    };

    switch (chartType) {
      case 'area':
        return (
          <AreaChart {...commonProps}>
            <CartesianGrid strokeDasharray="3 3" className="stroke-[hsl(var(--border))]" />
            <XAxis {...xAxisProps} />
            <YAxis {...yAxisProps} />
            <Tooltip content={<CustomTooltip />} />
            <Legend />
            {seriesKeys.map((key, i) => (
              <Area
                key={key}
                type="monotone"
                dataKey={key}
                stroke={COLORS[i % COLORS.length]}
                fill={COLORS[i % COLORS.length]}
                fillOpacity={0.1}
                strokeWidth={2}
                dot={false}
              />
            ))}
          </AreaChart>
        );
      case 'bar':
        return (
          <BarChart {...commonProps}>
            <CartesianGrid strokeDasharray="3 3" className="stroke-[hsl(var(--border))]" />
            <XAxis {...xAxisProps} />
            <YAxis {...yAxisProps} />
            <Tooltip content={<CustomTooltip />} />
            <Legend />
            {seriesKeys.map((key, i) => (
              <Bar key={key} dataKey={key} fill={COLORS[i % COLORS.length]} />
            ))}
          </BarChart>
        );
      default:
        return (
          <LineChart {...commonProps}>
            <CartesianGrid strokeDasharray="3 3" className="stroke-[hsl(var(--border))]" />
            <XAxis {...xAxisProps} />
            <YAxis {...yAxisProps} />
            <Tooltip content={<CustomTooltip />} />
            <Legend />
            {seriesKeys.map((key, i) => (
              <Line
                key={key}
                type="monotone"
                dataKey={key}
                stroke={COLORS[i % COLORS.length]}
                strokeWidth={2}
                dot={false}
              />
            ))}
          </LineChart>
        );
    }
  };

  return (
    <Card>
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
      </CardHeader>
      <CardContent>
        <ResponsiveContainer width="100%" height={height}>
          {renderChart()}
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
}

function CustomTooltip({
  active,
  payload,
  label,
}: {
  active?: boolean;
  payload?: Array<{ name: string; value: number; color: string }>;
  label?: string;
}) {
  if (!active || !payload?.length) return null;

  return (
    <div className="rounded-md border border-[hsl(var(--border))] bg-[hsl(var(--background))] p-3 shadow-md">
      <p className="mb-1 text-xs text-[hsl(var(--muted-foreground))]">
        {label ? new Date(label).toLocaleString() : ''}
      </p>
      {payload.map((entry) => (
        <p key={entry.name} className="text-sm" style={{ color: entry.color }}>
          {entry.name}: {typeof entry.value === 'number' ? entry.value.toFixed(2) : entry.value}
        </p>
      ))}
    </div>
  );
}

function getSeriesLabel(metric: Record<string, string>): string {
  const { __name__, ...rest } = metric;
  const parts = Object.values(rest).filter(Boolean);
  if (parts.length > 0) return parts.join(' / ');
  return __name__ ?? 'value';
}

function getSeriesKeys(data: MetricResult[]): string[] {
  return data.map((result) => getSeriesLabel(result.metric));
}

function transformData(data: MetricResult[]): Record<string, unknown>[] {
  const timeMap = new Map<number, Record<string, unknown>>();

  for (const result of data) {
    const label = getSeriesLabel(result.metric);
    for (const [timestamp, value] of result.values) {
      const ts = timestamp * 1000;
      if (!timeMap.has(ts)) {
        timeMap.set(ts, { time: new Date(ts).toISOString() });
      }
      const entry = timeMap.get(ts)!;
      entry[label] = parseFloat(value);
    }
  }

  return Array.from(timeMap.values()).sort((a, b) => String(a.time).localeCompare(String(b.time)));
}
