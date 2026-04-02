import { useState, useRef } from 'react';
import { useExecutionStore } from '../../store/executionStore';
import { useWorkflowStore } from '../../store/workflowStore';
import './DebugDrawer.css';

export function DebugDrawer() {
  const { debugDrawerOpen, setDebugDrawerOpen, status, streamingOutput, audioUrl, error, startExecution, handleStreamEvent, resetExecution } =
    useExecutionStore();
  const { nodes, edges } = useWorkflowStore();
  const [inputText, setInputText] = useState('');
  const audioRef = useRef<HTMLAudioElement>(null);

  if (!debugDrawerOpen) return null;

  const handleRun = async () => {
    if (!inputText.trim()) return;
    resetExecution();
    startExecution();

    try {
      const response = await fetch('/api/v1/executions/stream', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          nodes: nodes.map((n) => ({
            id: n.id,
            type: n.data.nodeType,
            providerType: n.data.providerType,
            label: n.data.label,
            positionX: n.position.x,
            positionY: n.position.y,
            config: n.data.config,
          })),
          edges: edges.map((e) => ({
            id: e.id,
            source: e.source,
            target: e.target,
          })),
          input: { text: inputText },
        }),
      });

      if (!response.ok) {
        handleStreamEvent({ type: 'execution_error', data: `HTTP ${response.status}` });
        return;
      }

      const reader = response.body?.getReader();
      const decoder = new TextDecoder();
      if (!reader) return;

      let buffer = '';
      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split('\n');
        buffer = lines.pop() || '';

        for (const line of lines) {
          if (line.startsWith('data: ')) {
            try {
              const event = JSON.parse(line.slice(6));
              handleStreamEvent(event);
            } catch {
              // ignore parse errors
            }
          }
        }
      }
    } catch (err) {
      handleStreamEvent({
        type: 'execution_error',
        data: err instanceof Error ? err.message : 'Unknown error',
      });
    }
  };

  return (
    <div className="debug-drawer">
      <div className="debug-drawer-header">
        <h3>调试</h3>
        <button className="debug-close-btn" onClick={() => setDebugDrawerOpen(false)}>
          &times;
        </button>
      </div>
      <div className="debug-drawer-body">
        <div className="debug-input-section">
          <label>输入文本</label>
          <textarea
            rows={4}
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            placeholder="请输入要测试的文本..."
          />
          <button
            className="debug-run-btn"
            onClick={handleRun}
            disabled={status === 'running' || !inputText.trim()}
          >
            {status === 'running' ? '执行中...' : '运行'}
          </button>
        </div>

        {streamingOutput && (
          <div className="debug-output-section">
            <label>大模型输出</label>
            <div className="debug-output-text">{streamingOutput}</div>
          </div>
        )}

        {audioUrl && (
          <div className="debug-audio-section">
            <label>音频输出</label>
            <audio ref={audioRef} src={audioUrl} controls className="debug-audio-player" />
          </div>
        )}

        {error && (
          <div className="debug-error-section">
            <label>错误</label>
            <div className="debug-error-text">{error}</div>
          </div>
        )}

        {status === 'completed' && (
          <div className="debug-status-success">执行完成</div>
        )}
      </div>
    </div>
  );
}
