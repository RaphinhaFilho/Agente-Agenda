import type { ReactNode } from 'react';
import { cn } from '@/lib/cn';

interface BadgeProps {
  children: ReactNode;
  tone?: 'success' | 'neutral' | 'danger' | 'info';
}

export function Badge({ children, tone = 'neutral' }: BadgeProps) {
  return (
    <span
      className={cn(
        'inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium',
        tone === 'success' && 'bg-emerald-100 text-emerald-800',
        tone === 'neutral' && 'bg-slate-100 text-slate-700',
        tone === 'danger' && 'bg-red-100 text-red-700',
        tone === 'info' && 'bg-blue-100 text-blue-800',
      )}
    >
      {children}
    </span>
  );
}
