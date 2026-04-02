import { Handle, Position, type NodeProps, type Node } from '@xyflow/react';
import type { WorkflowNodeData, AudioNodeConfig } from '../../types';
import './nodes.css';

type AudioNodeType = Node<WorkflowNodeData, 'audioNode'>;

export function AudioNode({ data, selected }: NodeProps<AudioNodeType>) {
  const config = data.config as AudioNodeConfig;
  return (
    <div className={`workflow-node audio-node ${selected ? 'selected' : ''}`}>
      <Handle type="target" position={Position.Top} className="node-handle" />
      <div className="node-header">
        <span className="node-icon">&#x1F3A4;</span>
        <span className="node-label">{data.label}</span>
      </div>
      <div className="node-body">
        <span className="node-meta">
          {config.providerType === 'MINIMAX' ? 'MiniMax' : 'Qwen TTS'}
        </span>
      </div>
      <Handle type="source" position={Position.Bottom} className="node-handle" />
    </div>
  );
}
