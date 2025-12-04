import type { Metadata } from "next";
import "../styles/globals.css";
import { Space_Grotesk } from "next/font/google";
import { Toaster } from "react-hot-toast";
import { AuthProvider } from "../components/providers/AuthProvider";

const spaceGrotesk = Space_Grotesk({ subsets: ["latin"], variable: "--font-display" });

export const metadata: Metadata = {
  title: "Leap Observability",
  description: "API Monitoring & Observability Dashboard"
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  // Root layout wires shared fonts + toast host so each route stays lean.
  return (
    <html lang="en" className={spaceGrotesk.variable}>
      <body>
        <AuthProvider>{children}</AuthProvider>
        <Toaster position="top-right" />
      </body>
    </html>
  );
}
