import { useEffect, useState } from "react";
import { getStorageAnalytics } from "../services/analyticsApi";
import type { StorageAnalytics } from "../services/analyticsApi";

function formatBytes(bytes: number) {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 ** 2) return `${(bytes / 1024).toFixed(1)} KB`;
    if (bytes < 1024 ** 3) return `${(bytes / 1024 ** 2).toFixed(1)} MB`;
    return `${(bytes / 1024 ** 3).toFixed(1)} GB`;
}

function Analytics() {
    const [analytics, setAnalytics] = useState<StorageAnalytics | null>(null);
    const [error, setError] = useState(false);

    useEffect(() => {
        getStorageAnalytics()
            .then(setAnalytics)
            .catch(() => setError(true));
    }, []);

    return (
        <main className="home-page">
            <header className="home-header">
                <div>
                    <p className="eyebrow">Reports</p>
                    <h1>Storage analytics</h1>
                </div>
                <a className="btn btn-outline-primary" href="/home">Back to workspace</a>
            </header>
            {error && <p className="text-danger mt-4">Unable to load analytics.</p>}
            {analytics && (
                <section className="workspace-section analytics-grid">
                    <article className="analytics-card"><span>Files</span><strong>{analytics.totalFiles}</strong></article>
                    <article className="analytics-card"><span>Versions</span><strong>{analytics.totalVersions}</strong></article>
                    <article className="analytics-card"><span>Logical storage</span><strong>{formatBytes(analytics.logicalBytes)}</strong></article>
                    <article className="analytics-card"><span>Physical storage</span><strong>{formatBytes(analytics.physicalBytes)}</strong></article>
                    <article className="analytics-card"><span>Storage saved</span><strong>{formatBytes(analytics.savedBytes)}</strong></article>
                    <article className="analytics-card"><span>Duplicate groups</span><strong>{analytics.duplicateGroups}</strong></article>
                    <article className="analytics-card"><span>Linked files</span><strong>{analytics.linkedFiles}</strong></article>
                </section>
            )}
        </main>
    );
}

export default Analytics;