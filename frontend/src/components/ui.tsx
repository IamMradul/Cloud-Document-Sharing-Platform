import { cn } from '../utils';
import { ReactNode, forwardRef } from 'react';

export function Button({ className, children, ...props }: React.ButtonHTMLAttributes<HTMLButtonElement> & { children: ReactNode }) {
  return (
    <button
      className={cn('rounded-xl bg-aurora-500 px-4 py-2 text-sm font-semibold text-white shadow-glow transition hover:bg-aurora-400 disabled:opacity-50', className)}
      {...props}
    >
      {children}
    </button>
  );
}

export function Card({ className, children }: { className?: string; children: ReactNode }) {
  return <div className={cn('rounded-2xl border border-white/10 bg-white/5 p-4 shadow-glow backdrop-blur', className)}>{children}</div>;
}

export const Input = forwardRef<HTMLInputElement, React.InputHTMLAttributes<HTMLInputElement>>(
  (props, ref) => (
    <input 
      ref={ref}
      className="w-full rounded-xl border border-white/10 bg-ink-900/60 px-3 py-2 text-sm text-slate-100 outline-none placeholder:text-slate-500 focus:border-aurora-400" 
      {...props} 
    />
  )
);
Input.displayName = 'Input';

export const Select = forwardRef<HTMLSelectElement, React.SelectHTMLAttributes<HTMLSelectElement>>(
  (props, ref) => (
    <select 
      ref={ref}
      className="w-full rounded-xl border border-white/10 bg-ink-900/60 px-3 py-2 text-sm text-slate-100 outline-none focus:border-aurora-400" 
      {...props} 
    />
  )
);
Select.displayName = 'Select';

export function Badge({ children }: { children: ReactNode }) {
  return <span className="inline-flex items-center rounded-full border border-white/10 bg-white/5 px-2.5 py-1 text-xs text-slate-200">{children}</span>;
}
