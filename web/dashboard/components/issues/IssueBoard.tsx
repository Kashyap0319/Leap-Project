'use client';

import { Issue } from "../../lib/api/types";

interface Props {
  issues: Issue[];
}

export const IssueBoard = ({ issues }: Props) => (
  <section className="issue-board">
    {issues.map((issue) => (
      <article key={issue.id} className="issue-card">
        <header>
          <p className={`pill pill--${issue.severity}`}>{issue.severity}</p>
          <span>v{issue.version}</span>
        </header>
        <h4>{issue.summary}</h4>
        <p>Status: {issue.status}</p>
        <p>Owner: {issue.assignee ?? 'Triage'}</p>
        <small>Updated {new Date(issue.updatedAt).toLocaleString()}</small>
        <button className="btn btn--ghost">View history</button>
      </article>
    ))}
  </section>
);
