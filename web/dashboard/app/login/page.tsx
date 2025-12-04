'use client';

import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useAuth } from "../../components/providers/AuthProvider";
import { useRouter } from "next/navigation";

const schema = z.object({
  email: z.string().email(),
  password: z.string().min(6)
});

type FormValues = z.infer<typeof schema>;

export default function LoginPage() {
  const router = useRouter();
  const { login, loading } = useAuth();
  const {
    register,
    handleSubmit,
    formState: { errors }
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  const onSubmit = async (values: FormValues) => {
    await login(values.email, values.password);
    router.replace("/logs");
  };

  return (
    <main className="login">
      <form className="card" onSubmit={handleSubmit(onSubmit)}>
        <div>
          <p className="eyebrow">restricted access</p>
          <h2>Sign in to observability</h2>
          <p>JWT-backed RBAC keeps telemetry safe.</p>
        </div>
        <label>
          Email
          <input type="email" {...register("email")} />
          {errors.email && <span className="error">{errors.email.message}</span>}
        </label>
        <label>
          Password
          <input type="password" {...register("password")} />
          {errors.password && <span className="error">{errors.password.message}</span>}
        </label>
        <button type="submit" className="btn btn--primary" disabled={loading}>
          {loading ? "Authenticating..." : "Enter Platform"}
        </button>
      </form>
    </main>
  );
}
