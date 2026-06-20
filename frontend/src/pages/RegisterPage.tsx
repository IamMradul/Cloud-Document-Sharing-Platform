import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { Link, useNavigate } from 'react-router-dom';
import { register as registerUser } from '../api/auth';
import { useAuthStore } from '../store/authStore';
import { Button, Card, Input } from '../components/ui';

const schema = z.object({
  name: z.string().min(2, 'Name must be at least 2 characters'),
  email: z.string().email('Invalid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters')
});

type FormValues = z.infer<typeof schema>;

export default function RegisterPage() {
  const [apiError, setApiError] = useState<string>('');
  const setSession = useAuthStore((state) => state.setSession);
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors, isSubmitting }, getValues, watch } = useForm<FormValues>({ resolver: zodResolver(schema) });
  
  const watchedValues = watch();
  console.log('Form values:', watchedValues);
  console.log('Form errors:', errors);

  const onSubmit = async (values: FormValues) => {
    console.log('Form submitted with values:', values);
    setApiError('');
    try {
      const session = await registerUser(values.name, values.email, values.password);
      setSession(session);
      navigate('/');
    } catch (error: any) {
      const message = error?.response?.data?.message || error?.message || 'Registration failed. Please try again.';
      setApiError(message);
      console.error('Registration error:', error);
    }
  };

  return (
    <div className="grid min-h-screen place-items-center bg-mesh px-4 py-10">
      <Card className="w-full max-w-md">
        <div className="text-3xl font-semibold text-white">Create account</div>
        <form className="mt-6 space-y-4" onSubmit={handleSubmit(onSubmit)}>
          {apiError && (
            <div className="rounded-lg bg-red-500/20 p-3 text-sm text-red-400 border border-red-500/30">
              {apiError}
            </div>
          )}
          <div>
            <Input placeholder="Full name" {...register('name')} />
            {errors.name && <p className="mt-1 text-sm text-red-400">{errors.name.message}</p>}
          </div>
          <div>
            <Input placeholder="Email" {...register('email')} />
            {errors.email && <p className="mt-1 text-sm text-red-400">{errors.email.message}</p>}
          </div>
          <div>
            <Input placeholder="Password" type="password" {...register('password')} />
            {errors.password && <p className="mt-1 text-sm text-red-400">{errors.password.message}</p>}
          </div>
          <Button type="submit" className="w-full" disabled={isSubmitting}>
            {isSubmitting ? 'Creating account...' : 'Create account'}
          </Button>
        </form>
        <p className="mt-4 text-sm text-slate-400">
          Already have an account? <Link to="/login" className="text-aurora-400">Sign in</Link>
        </p>
      </Card>
    </div>
  );
}
