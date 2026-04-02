import {
  ReactFlow,
  Background,
  Controls,
  MiniMap,
  type NodeTypes,
  type Node,
} from '@xyflow/react';
import '@xyflow/react/dist/style.css';
import { useCallback } from 'react';
import { useWorkflowStore } from '../../store/workflowStore';
import { InputNode, LLMNode, AudioNode, EndNode } from '../nodes';
import type { WorkflowNodeData, NodeTemplate } from '../../types';
import './WorkflowCanvas.css';

const nodeTypes: NodeTypes = {
  inputNode: InputNode,
  llmNode: LLMNode,
  audioNode: AudioNode,
  endNode: EndNode,
};

const nodeTypeMap: Record<string, string> = {
  INPUT: 'inputNode',
  LLM: 'llmNode',
  AUDIO: 'audioNode',
  END: 'endNode',
};

let nodeIdCounter = 100;

export function WorkflowCanvas() {
  const { nodes, edges, onNodesChange, onEdgesChange, onConnect, addNode, selectNode } =
    useWorkflowStore();

  const onNodeClick = useCallback(
    (_: React.MouseEvent, node: Node<WorkflowNodeData>) => {
      selectNode(node.id);
    },
    [selectNode],
  );

  const onPaneClick = useCallback(() => {
    selectNode(null);
  }, [selectNode]);

  const onDragOver = useCallback((event: React.DragEvent) => {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';
  }, []);

  const onDrop = useCallback(
    (event: React.DragEvent) => {
      event.preventDefault();
      const templateJson = event.dataTransfer.getData('application/knowagent-node');
      if (!templateJson) return;

      const template: NodeTemplate = JSON.parse(templateJson);
      const reactFlowBounds = (event.target as HTMLElement)
        .closest('.react-flow')
        ?.getBoundingClientRect();
      if (!reactFlowBounds) return;

      const position = {
        x: event.clientX - reactFlowBounds.left - 80,
        y: event.clientY - reactFlowBounds.top - 20,
      };

      const newNode: Node<WorkflowNodeData> = {
        id: `${template.type.toLowerCase()}-${++nodeIdCounter}`,
        type: nodeTypeMap[template.type],
        position,
        data: {
          nodeType: template.type,
          label: template.label,
          providerType: template.providerType,
          config: { ...template.defaultConfig },
        },
      };

      addNode(newNode);
    },
    [addNode],
  );

  return (
    <div className="workflow-canvas">
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        onConnect={onConnect}
        onNodeClick={onNodeClick}
        onPaneClick={onPaneClick}
        onDragOver={onDragOver}
        onDrop={onDrop}
        nodeTypes={nodeTypes}
        fitView
        deleteKeyCode="Delete"
        className="react-flow-canvas"
      >
        <Background gap={16} size={1} color="#f0f0f0" />
        <Controls />
        <MiniMap
          nodeStrokeWidth={3}
          pannable
          zoomable
          style={{ border: '1px solid #e0e0e0', borderRadius: 8 }}
        />
      </ReactFlow>
    </div>
  );
}
