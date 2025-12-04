import { AuthGuard } from "../../components/layout/AuthGuard";
import { Sidebar } from "../../components/layout/Sidebar";
import { TopBar } from "../../components/layout/TopBar";

export default function ObservabilityLayout({ children }: { children: React.ReactNode }) {
  // Protected layout marries guard + chrome so feature pages stay focused on domain logic.
  return (
    <AuthGuard>
      <div className="shell">
        <Sidebar />
        <div className="shell__main">
          <TopBar />
          <div className="shell__content">{children}</div>
        </div>
      </div>
    </AuthGuard>
  );
}
