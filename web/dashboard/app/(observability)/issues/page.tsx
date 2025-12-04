'use client';

import useSWR from "swr";
import { ApiClient } from "../../lib/api/client";
import { useAuth } from "../../components/providers/AuthProvider";
import { IssueBoard } from "../../components/issues/IssueBoard";

export default function IssuesPage() {
  const { token } = useAuth();
  const { data: issues = [] } = useSWR(token ? ["issues"] : null, () => ApiClient.fetchIssues(token!));

  return (
    <div className="stack">
      <div className="split">
        <div>
          <p className="eyebrow">Issue Ops</p>
          <h2>Alert-linked issue queue</h2>
          <p>Optimistic locking ensures concurrent analysts never trample each other.</p>
        </div>
        <button className="btn btn--ghost">New Issue</button>
      </div>
      <IssueBoard issues={issues} />
    </div>
  );
}
