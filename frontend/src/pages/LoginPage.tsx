import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useNavigate, Link } from 'react-router-dom';
import { login } from '../api/auth';
import { useAuthStore } from '../store/authStore';
import { Button, Card, Input } from '../components/ui';

const schema = z.object({
  email: z.string().email('Invalid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters')
});

type FormValues = z.infer<typeof schema>;

export default function LoginPage() {
  const [apiError, setApiError] = useState<string>('');
  const setSession = useAuthStore((state) => state.setSession);
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormValues>({ resolver: zodResolver(schema) });

  const onSubmit = async (values: FormValues) => {
    setApiError('');
    try {
      const session = await login(values.email, values.password);
      setSession(session);
      navigate('/');
    } catch (error: any) {
      const message = error?.response?.data?.message || error?.message || 'Login failed. Please try again.';
      setApiError(message);
      console.error('Login error:', error);
    }
  };

  return (
    <div className="grid min-h-screen place-items-center bg-mesh px-4 py-10">
      <Card className="w-full max-w-md">
        <div className="text-3xl font-semibold text-white">Welcome back</div>
        <p className="mt-2 text-sm text-slate-400">Sign in to your local CloudDocs workspace.</p>
        <form className="mt-6 space-y-4" onSubmit={handleSubmit(onSubmit)}>
          {apiError && (
            <div className="rounded-lg bg-red-500/20 p-3 text-sm text-red-400 border border-red-500/30">
              {apiError}
            </div>
          )}
          <div>
            <Input placeholder="Email" {...register('email')} />
            {errors.email && <p className="mt-1 text-xs text-red-300">{errors.email.message}</p>}
          </div>
          <div>
            <Input placeholder="Password" type="password" {...register('password')} />
            {errors.password && <p className="mt-1 text-xs text-red-300">{errors.password.message}</p>}
          </div>
          <Button type="submit" className="w-full" disabled={isSubmitting}>
            {isSubmitting ? 'Signing in...' : 'Sign in'}
          </Button>
        </form>
        <p className="mt-4 text-sm text-slate-400">
          No account yet? <Link to="/register" className="text-aurora-400">Create one</Link>
        </p>
      </Card>
    </div>
  );
}
