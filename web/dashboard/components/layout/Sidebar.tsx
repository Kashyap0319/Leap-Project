"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import clsx from "clsx";

const links = [
  { href: "/logs", label: "Log Explorer" },
  { href: "/alerts", label: "Alerts" },
  { href: "/issues", label: "Issues" },
  { href: "/settings", label: "Configs" }
];

export const Sidebar = () => {
  const pathname = usePathname();
  return (
    <aside className="sidebar">
      <div className="logo">Leap APM</div>
      <nav>
        {links.map((link) => (
          <Link key={link.href} href={link.href} className={clsx("nav-link", { active: pathname.startsWith(link.href) })}>
            {link.label}
          </Link>
        ))}
      </nav>
    </aside>
  );
};
